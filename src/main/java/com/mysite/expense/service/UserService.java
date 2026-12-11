package com.mysite.expense.service;

import com.mysite.expense.dto.UserDTO;
import com.mysite.expense.entity.User;
import com.mysite.expense.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;
@Service
@RequiredArgsConstructor //필드에 객체들을 생성자 주입
public class UserService {

    private final UserRepository userRepo;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    //저장 메소드
    public void save(UserDTO userDTO) {
        userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        User user = mapToEntity(userDTO);
        user.setUserId(UUID.randomUUID().toString()); //랜덤 유저 id
        userRepo.save(user);
    }
    //userDto 객체를 user로 변환
    private User mapToEntity(UserDTO userDTO) {
        return modelMapper.map(userDTO,User.class);

    }
    //인증된 유저를 가져오기(로그인)
    public User getLoggedInUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String loginUserEmail = auth.getName(); //유저네임이 이메일
        return userRepo.findByEmail(loginUserEmail).orElseThrow(()->
                new UsernameNotFoundException("이메일을 찾을수 없습니다"));
    }
}
