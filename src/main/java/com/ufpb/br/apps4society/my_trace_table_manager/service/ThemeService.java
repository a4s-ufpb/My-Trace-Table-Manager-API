package com.ufpb.br.apps4society.my_trace_table_manager.service;

import com.ufpb.br.apps4society.my_trace_table_manager.dto.theme.ThemeRequest;
import com.ufpb.br.apps4society.my_trace_table_manager.dto.theme.ThemeResponse;
import com.ufpb.br.apps4society.my_trace_table_manager.entity.Theme;
import com.ufpb.br.apps4society.my_trace_table_manager.entity.TraceTable;
import com.ufpb.br.apps4society.my_trace_table_manager.entity.User;
import com.ufpb.br.apps4society.my_trace_table_manager.entity.role.Role;
import com.ufpb.br.apps4society.my_trace_table_manager.repository.ThemeRepository;
import com.ufpb.br.apps4society.my_trace_table_manager.repository.TraceTableRepository;
import com.ufpb.br.apps4society.my_trace_table_manager.repository.UserRepository;
import com.ufpb.br.apps4society.my_trace_table_manager.service.exception.ThemeNotFoundException;
import com.ufpb.br.apps4society.my_trace_table_manager.service.exception.TraceNotFoundException;
import com.ufpb.br.apps4society.my_trace_table_manager.service.exception.UserNotFoundException;
import com.ufpb.br.apps4society.my_trace_table_manager.service.exception.UserNotHavePermissionException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ThemeService {
    private final ThemeRepository themeRepository;
    private final UserRepository userRepository;
    private final TraceTableRepository traceTableRepository;
    private final MinioService minioService;

    public ThemeService(ThemeRepository themeRepository, UserRepository userRepository,
            TraceTableRepository traceTableRepository, MinioService minioService) {
        this.themeRepository = themeRepository;
        this.userRepository = userRepository;
        this.traceTableRepository = traceTableRepository;
        this.minioService = minioService;
    }

    public ThemeResponse insertTheme(ThemeRequest themeRequest, Long userId, Long loggedUserId) throws UserNotHavePermissionException {
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        User loggedUser = userRepository.findById(loggedUserId)
                .orElseThrow(() -> new UserNotFoundException("Usuário logado não encontrado"));

        // Admins podem criar temas para outros usuários, professores apenas para si mesmos
        if (!userId.equals(loggedUserId) && loggedUser.getRole() != Role.ADMIN) {
            throw new UserNotHavePermissionException("Não é possível criar um tema para outro usuário");
        }

        Theme theme = new Theme(themeRequest, creator);

        themeRepository.save(theme);

        return theme.entityToResponse();
    }

    public List<ThemeResponse> findAllThemes() {
        List<Theme> themes = themeRepository.findAll();
        return themes.stream()
                .map(Theme::entityToResponse)
                .toList();
    }

    public ThemeResponse findThemeById(Long themeId) {
        Theme theme = themeRepository.findById(themeId)
                .orElseThrow(() -> new ThemeNotFoundException("Tema não encontrado!"));
        return theme.entityToResponse();
    }

    public ThemeResponse findThemeByName(String themeName) {
        Theme theme = themeRepository.findByNameEqualsIgnoreCase(themeName)
                .orElseThrow(() -> new ThemeNotFoundException("Tema não encontrado!"));
        return theme.entityToResponse();
    }

    public List<ThemeResponse> findThemesByUser(Long userId) {
        User creator = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        List<Theme> themes = themeRepository.findByCreator(creator);
        return themes.stream()
                .map(Theme::entityToResponse)
                .toList();
    }

    public Page<ThemeResponse> findAllThemesByTraceTable(Pageable pageable, Long traceTableId) {
        if (traceTableRepository.findById(traceTableId).isEmpty()) {
            throw new TraceNotFoundException("Trace Table não encontrado com id %s.".formatted(traceTableId));
        }
        Page<Theme> themes = themeRepository.findByTraceTables_Id(pageable, traceTableId);
        return themes.map(Theme::entityToResponse);
    }

    @Transactional
    public void removeTheme(Long themeId, Long userId, User loggedUSer) throws UserNotHavePermissionException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        Theme theme = themeRepository.findById(themeId)
                .orElseThrow(() -> new ThemeNotFoundException("Tema não encontrado!"));

        if (loggedUSer.userHavePermission(theme.getCreator())) {
            throw new UserNotHavePermissionException("Esse usuário não tem permissão para remover esse tema!");
        }

        removeThemeAssociationsFromTraceTable(theme);
        themeRepository.delete(theme);
    }

    @Transactional
    private void removeThemeAssociationsFromTraceTable(Theme theme) {
        Page<TraceTable> traceTables = traceTableRepository.findByThemes_Id(Pageable.unpaged(), theme.getId());

        for (TraceTable traceTable : traceTables) {
            traceTable.getThemes().remove(theme);

            if (traceTable.getThemes().isEmpty()) {
                traceTableRepository.delete(traceTable);
                minioService.deleteObject(traceTable.getImgName());
            } else {
                traceTableRepository.save(traceTable);
            }
        }
    }

    public ThemeResponse updateTheme(ThemeRequest newTheme, Long themeId, Long userId, User loggedUSer)
            throws UserNotHavePermissionException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        Theme theme = themeRepository.findById(themeId)
                .orElseThrow(() -> new ThemeNotFoundException("Tema não encontrado!"));

        if (loggedUSer.userHavePermission(theme.getCreator())) {
            throw new UserNotHavePermissionException("Esse usuário não tem permissão para remover esse tema!");
        }

        updateData(newTheme, theme);

        themeRepository.save(theme);

        return theme.entityToResponse();
    }

    private void updateData(ThemeRequest newTheme, Theme theme) {
        theme.setName(newTheme.name());
    }
}
