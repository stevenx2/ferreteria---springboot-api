package com.johan.ferreteria.controllers;

import com.johan.ferreteria.security.dto.AppUserResponseDTO;
import com.johan.ferreteria.security.services.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/v1/users")
@RestController
@RequiredArgsConstructor
public class UsersController {


    private final AppUserService appUserService;

    @GetMapping("/{id}")
    public ResponseEntity<AppUserResponseDTO> findById(@PathVariable("id") Integer id){
       return  ResponseEntity.ok(appUserService.findById(id));
    }
}
