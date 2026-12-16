package com.johan.ferreteria.security.services;

import com.johan.ferreteria.problem.ResourceNotFoundException;
import com.johan.ferreteria.security.dto.AppUserResponseDTO;
import com.johan.ferreteria.security.entities.AppUser;
import com.johan.ferreteria.security.repositories.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * servicio de usuarios
 */
@Transactional
@Service
@RequiredArgsConstructor
public class AppUserServiceImpl implements AppUserService {

    private final AppUserRepository appUserRepository;
    private final MessageSource messageSource;

    /**
     * encontrar un usuario mediante su id
     * @param id id del usuario
     * @return el usuario encontrado
     */
    @Override
    public AppUserResponseDTO findById(Integer id) {
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("user.notFound", null, LocaleContextHolder.getLocale())
                ));


        if (!user.getEnabled()) {
            throw new ResourceNotFoundException(
                    messageSource.getMessage("user.notFound", null, LocaleContextHolder.getLocale())
            );
        }

        return this.mapUser(user);
    }


    /**
     * Mapea un usuario a una clase de transferencia de datos que no expone campos importantes como la contraseña
     *
     * @param appUser el usuario proveniente de la base de datos
     * @return el objeto mapeado
     */
    private AppUserResponseDTO mapUser(AppUser appUser) {
        return new AppUserResponseDTO(appUser.getId(), appUser.getUsername(), appUser.getEnabled());
    }
}
