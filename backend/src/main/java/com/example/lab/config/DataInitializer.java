package com.example.lab.config;

import com.example.lab.entity.User;
import com.example.lab.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword("admin"); // Plain text for simplicity as per prototype
                admin.setRole("ADMIN");
                admin.setName("系统管理员");
                userRepository.save(admin);
                System.out.println("Admin user created: admin/admin");
            }
            
            if (userRepository.findByUsername("teacher").isEmpty()) {
                User teacher = new User();
                teacher.setUsername("teacher");
                teacher.setPassword("123456");
                teacher.setRole("TEACHER");
                teacher.setName("张老师");
                userRepository.save(teacher);
            }
            
            if (userRepository.findByUsername("student").isEmpty()) {
                User student = new User();
                student.setUsername("student");
                student.setPassword("123456");
                student.setRole("STUDENT");
                student.setName("李同学");
                userRepository.save(student);
            }
        };
    }
}
