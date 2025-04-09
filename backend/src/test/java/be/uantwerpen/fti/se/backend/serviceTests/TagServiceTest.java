package be.uantwerpen.fti.se.backend.serviceTests;

import be.uantwerpen.fti.se.backend.model.products.Tag;
import be.uantwerpen.fti.se.backend.repository.TagRepository;
import be.uantwerpen.fti.se.backend.service.TagService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TagServiceTest {

    @Mock
    private TagRepository tagRepository;

    @InjectMocks
    private TagService tagService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindAll() {
        when(tagRepository.findAll()).thenReturn(List.of(new Tag(), new Tag()));
        assertEquals(2, tagService.findAll().size());
    }

    @Test
    void testFindById() {
        Tag tag = new Tag();
        tag.setId(1L);
        when(tagRepository.findById(1L)).thenReturn(Optional.of(tag));
        assertEquals(tag, tagService.findById(1L));
    }

    @Test
    void testCreate() {
        Tag tag = new Tag();
        tag.setName("test");
        when(tagRepository.save(tag)).thenReturn(tag);
        assertEquals(tag, tagService.create(tag));
    }

    @Test
    void testUpdate() {
        Tag existing = new Tag();
        existing.setId(1L);
        existing.setName("old");
        existing.setColor("red");

        Tag updated = new Tag();
        updated.setName("new");
        updated.setColor("blue");

        when(tagRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(tagRepository.save(any())).thenReturn(existing);

        Tag result = tagService.update(1L, updated);
        assertEquals("new", result.getName());
        assertEquals("blue", result.getColor());
    }

    @Test
    void testDelete() {
        tagService.delete(1L);
        verify(tagRepository).deleteById(1L);
    }
}