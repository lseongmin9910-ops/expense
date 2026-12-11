package com.mysite.expense.service;

import com.mysite.expense.dto.ExpenseDTO;
import com.mysite.expense.dto.ExpenseFilterDTO;
import com.mysite.expense.entity.Expense;
import com.mysite.expense.entity.User;
import com.mysite.expense.exception.ExpenseNotFoundException;
import com.mysite.expense.repository.ExpenseRepository;
import com.mysite.expense.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expRepo;
    private final ModelMapper modelMapper;
    private final UserService userService;


    //모든 비용리스트 조회(유저별)
    public List<ExpenseDTO> getAllExpenses(){
        User user = userService.getLoggedInUser();
        List<Expense> list = expRepo.findByUserIdAndDateBetween(user.getId(), Date.valueOf(LocalDate.now().withDayOfMonth(1)), Date.valueOf(LocalDate.now()));
        List<ExpenseDTO> listDTO = list.stream()
                .map(expense -> mapToDTO(expense))
                .collect(Collectors.toList());
        return listDTO;
    }
    //검색어로 이름을 검색한 결과 리스트
    public List<ExpenseDTO> getFilterExpenses(ExpenseFilterDTO filterDTO) throws ParseException {
        String keyword = filterDTO.getKeyword();
        String sortBy = filterDTO.getSortBy();
        String startString = filterDTO.getStartDate();
        String endString = filterDTO.getEndDate();
        //sql 날짜로 문자열 시작일과 종료일을 변환
        Date startDay = !startString.isEmpty()? DateTimeUtil.convertStringToDate(startString):new Date(0);
        Date endDay = !endString.isEmpty()? DateTimeUtil.convertStringToDate(endString):new Date(System.currentTimeMillis());
        //키워드 검색시 시작일과 종료일도 AND 추가
        User user  = userService.getLoggedInUser();
        List<Expense> list = expRepo.findByNameContainingAndDateBetweenAndUserId(keyword,startDay,endDay, user.getId());
        List<ExpenseDTO> filterlist = list.stream().map(this::mapToDTO).collect(Collectors.toList());
        if(sortBy.equals("date")) {
            filterlist.sort((o1, o2) -> o2.getDate().compareTo(o1.getDate()));
        } else {
            filterlist.sort((o1, o2) -> o2.getAmount().compareTo(o1.getAmount()));
        }
        return filterlist;
    }
    //엔티티 => DTO 변환
    private ExpenseDTO mapToDTO(Expense expense) {
        ExpenseDTO expenseDTO = modelMapper.map(expense, ExpenseDTO.class);
        expenseDTO.setDateString(DateTimeUtil.convertDateToString(expenseDTO.getDate()));
        return expenseDTO;
    }
    //새로운 비용 저장
    public ExpenseDTO saveExpenseDetails(ExpenseDTO expenseDTO) throws ParseException {
        //1. DTO => Entity
        Expense expense = mapToEntity(expenseDTO);
        expense.setUser(userService.getLoggedInUser()); //로그인된 유저를 입력
        //2. DB에 저장(ID 있으면 수정, 없으면 새로 저장)
        expense= expRepo.save(expense);
        //3. Entity => DTO
        return mapToDTO(expense);
    }
    private Expense mapToEntity(ExpenseDTO expenseDTO) throws ParseException {
        Expense expense = modelMapper.map(expenseDTO, Expense.class);
        //1. expenseId 입력 ( 유니크 문자열 자동생성 )
        if (expenseDTO.getId() == null) {
            expense.setExpenseId(UUID.randomUUID().toString());
        }
        //2. date 입력
        expense.setDate(DateTimeUtil.convertStringToDate(expenseDTO.getDateString()));
        return expense;
    }
    public void deleteExpense(String id) {
        Expense expense = expRepo.findByExpenseId(id).orElseThrow(()->
                new ExpenseNotFoundException("해당 ID의 아이템을 찾을 수 없습니다. ID:" +id));
        expRepo.delete(expense);
    }
    //expenseId로 수정할 expense를 찾아 DTO로 리턴
    public ExpenseDTO getExpenseById(String id) {
        Expense expense = expRepo.findByExpenseId(id).orElseThrow(()->
                new ExpenseNotFoundException("해당 ID의 아이템을 찾을 수 없습니다. ID:" +id));
        ExpenseDTO expenseDTO = mapToDTO(expense);
        //Form의 날짜입력 형식은 2023-6-17 형식이기 때문에 날짜만 다시 변환
        expenseDTO.setDateString(DateTimeUtil.convertDateToInput(expense.getDate()));
        return expenseDTO;
    }
    // 리스트의 총비용을 계산
    public Long totalExpenses(List<ExpenseDTO> expenses) {
        Long sum = expenses.stream().map(x->x.getAmount())
                .reduce(0L, Long::sum);
        return sum;
    }

}