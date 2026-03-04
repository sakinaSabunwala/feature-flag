package com.featureflag.feature_flag_service.service;

import com.featureflag.feature_flag_service.dto.CreateFeatureDTO;
import com.featureflag.feature_flag_service.dto.UpdateFeatureDTO;
import com.featureflag.feature_flag_service.exception.DuplicateFeatureException;
import com.featureflag.feature_flag_service.model.Features;
import com.featureflag.feature_flag_service.repository.FeatureAvailabiltyRepository;
import com.featureflag.feature_flag_service.repository.FeatureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FeatureServiceTest {

    private FeatureRepository featureRepository;
    private FeatureAvailabiltyRepository featureAvailabiltyRepository;
    private FeatureService featureService;

    @BeforeEach
    void setUp() {
        featureRepository = Mockito.mock(FeatureRepository.class);
        featureAvailabiltyRepository = Mockito.mock(FeatureAvailabiltyRepository.class);
        featureService = new FeatureService();
        featureService.featureRepository = featureRepository;
        featureService.featureAvailabiltyRepository = featureAvailabiltyRepository;
    }

    @Test
    void createFeature_savesNewFeature_whenKeyIsUnique() {
        CreateFeatureDTO dto = new CreateFeatureDTO();
        dto.setFeatureKey("feature-1");
        dto.setDefaultState(true);
        dto.setDescription("test feature");

        when(featureRepository.findByFeatureKey("feature-1")).thenReturn(Optional.empty());

        Features saved = new Features();
        saved.setId(1L);
        saved.setFeatureKey("feature-1");
        saved.setDefaultState(true);
        saved.setDescription("test feature");

        when(featureRepository.save(any(Features.class))).thenReturn(saved);

        Features result = featureService.createFeature(dto);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("feature-1", result.getFeatureKey());
        assertTrue(result.getDefaultState());
        assertEquals("test feature", result.getDescription());

        ArgumentCaptor<Features> featureCaptor = ArgumentCaptor.forClass(Features.class);
        verify(featureRepository).save(featureCaptor.capture());
        Features toSave = featureCaptor.getValue();
        assertEquals("feature-1", toSave.getFeatureKey());
        assertTrue(toSave.getDefaultState());
        assertEquals("test feature", toSave.getDescription());
    }

    @Test
    void createFeature_throwsDuplicateFeatureException_whenKeyExists() {
        CreateFeatureDTO dto = new CreateFeatureDTO();
        dto.setFeatureKey("existing-key");
        dto.setDefaultState(false);

        when(featureRepository.findByFeatureKey("existing-key"))
                .thenReturn(Optional.of(new Features()));

        assertThrows(DuplicateFeatureException.class,
                () -> featureService.createFeature(dto));

        verify(featureRepository, never()).save(any());
    }

    @Test
    void getAllFeatures_returnsListFromRepository() {
        Features f1 = new Features();
        f1.setFeatureKey("f1");
        Features f2 = new Features();
        f2.setFeatureKey("f2");

        when(featureRepository.findAll()).thenReturn(List.of(f1, f2));

        List<Features> result = featureService.getAllFeatures();

        assertEquals(2, result.size());
        assertEquals("f1", result.get(0).getFeatureKey());
        assertEquals("f2", result.get(1).getFeatureKey());
    }

    @Test
    void getAllFeaturesByPageSize_usesRepositoryWithCorrectPageable() {
        Features f1 = new Features();
        f1.setFeatureKey("f1");
        Page<Features> page = new PageImpl<>(List.of(f1));

        when(featureRepository.findAll(any(Pageable.class))).thenReturn(page);

        Page<Features> result = featureService.getAllFeaturesByPageSize(1, 5);

        assertSame(page, result);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(featureRepository).findAll(pageableCaptor.capture());
        Pageable usedPageable = pageableCaptor.getValue();

        assertEquals(1, usedPageable.getPageNumber());
        assertEquals(5, usedPageable.getPageSize());
        assertEquals(Sort.by("featureKey"), usedPageable.getSort());
    }

    @Test
    void updateFeature_updatesExistingFeature() throws Exception {
        Features existing = new Features();
        existing.setFeatureKey("feature-1");
        existing.setDefaultState(false);
        existing.setDescription("old");

        when(featureRepository.findByFeatureKey("feature-1"))
                .thenReturn(Optional.of(existing));
        when(featureRepository.save(any(Features.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UpdateFeatureDTO dto = new UpdateFeatureDTO();
        dto.setDescription("new");
        dto.setDefaultState(true);

        Features result = featureService.updateFeature("feature-1", dto);

        assertSame(existing, result);
        assertEquals("new", result.getDescription());
        assertTrue(result.getDefaultState());
    }

    @Test
    void updateFeature_throwsException_whenFeatureNotFound() {
        when(featureRepository.findByFeatureKey("missing"))
                .thenReturn(Optional.empty());

        UpdateFeatureDTO dto = new UpdateFeatureDTO();
        dto.setDescription("desc");
        dto.setDefaultState(true);

        assertThrows(Exception.class,
                () -> featureService.updateFeature("missing", dto));
    }

    @Test
    void deleteFeature_deletesFeatureAndAvailability() {
        Features existing = new Features();
        existing.setFeatureKey("feature-1");

        when(featureRepository.findByFeatureKey("feature-1"))
                .thenReturn(Optional.of(existing));

        featureService.deleteFeature("feature-1");

        verify(featureAvailabiltyRepository).deleteByFeatureKey("feature-1");
        verify(featureRepository).delete(existing);
    }

    @Test
    void deleteFeature_throwsRuntimeException_whenFeatureNotFound() {
        when(featureRepository.findByFeatureKey("missing"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> featureService.deleteFeature("missing"));

        verify(featureAvailabiltyRepository, never()).deleteByFeatureKey(any());
        verify(featureRepository, never()).delete(any());
    }
}

