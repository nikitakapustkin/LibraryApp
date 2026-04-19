package org.nikitakapustkin.library.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.nikitakapustkin.library.model.AuthorCount;
import org.nikitakapustkin.library.model.Book;
import org.nikitakapustkin.library.repository.InMemoryBookRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceTest {

    private LibraryService service;

    @BeforeEach
    void setUp() {
        service = new LibraryService(new InMemoryBookRepository());
    }

    @Test
    @DisplayName("addBook сохраняет книгу и присваивает положительный id")
    void addBook_storesBook() {
        Book b = service.addBook("Название", "Автор", 2000);
        assertTrue(b.id() > 0);
        assertEquals("Название", b.title());
        assertEquals(1, service.listAll().size());
    }

    @Test
    @DisplayName("addBook отклоняет дубликат без учёта регистра")
    void addBook_duplicate_throws() {
        service.addBook("Название", "Автор", 2000);
        DuplicateBookException ex = assertThrows(
                DuplicateBookException.class,
                () -> service.addBook("НАЗВАНИЕ", "автор", 2001)
        );
        assertTrue(ex.getMessage().toLowerCase().contains("уже существует"));
        assertEquals(1, service.listAll().size());
    }

    @Test
    @DisplayName("listAll сохраняет порядок добавления")
    void listAll_preservesInsertionOrder() {
        service.addBook("B", "A1", 2001);
        service.addBook("A", "A2", 2002);
        service.addBook("C", "A3", 2003);
        List<Book> all = service.listAll();
        assertEquals(List.of("B", "A", "C"),
                all.stream().map(Book::title).toList());
    }

    @Test
    @DisplayName("removeBook возвращает удалённую книгу и уменьшает список")
    void removeBook_returnsDeleted() {
        Book b = service.addBook("Название", "Автор", 2000);
        Book deleted = service.removeBook(b.id());
        assertEquals(b.id(), deleted.id());
        assertEquals(0, service.listAll().size());
    }

    @Test
    @DisplayName("removeBook с неизвестным id бросает BookNotFoundException")
    void removeBook_notFound_throws() {
        BookNotFoundException ex = assertThrows(
                BookNotFoundException.class,
                () -> service.removeBook(9999)
        );
        assertTrue(ex.getMessage().contains("9999"));
    }

    @Test
    @DisplayName("find ищет подстроку без учёта регистра по названию и автору")
    void find_caseInsensitive() {
        service.addBook("Java основы", "Автор1", 2001);
        service.addBook("Введение в Java", "Автор2", 2002);
        service.addBook("Чистый код", "Автор3", 2003);

        List<Book> hits = service.find("JAVA");
        assertEquals(2, hits.size());

        List<Book> authorHits = service.find("втор1");
        assertEquals(1, authorHits.size());
        assertEquals("Автор1", authorHits.getFirst().author());

        assertTrue(service.find("автомобиль").isEmpty());
    }

    @Test
    @DisplayName("listSorted сортирует по году по возрастанию и по названию без учёта регистра")
    void listSorted_byYearAndTitle() {
        service.addBook("b", "x", 2020);
        service.addBook("A", "y", 1990);
        service.addBook("C", "z", 2005);

        List<Integer> years = service.listSorted(SortKey.YEAR).stream()
                .map(Book::year).toList();
        assertEquals(List.of(1990, 2005, 2020), years);

        List<String> titles = service.listSorted(SortKey.TITLE).stream()
                .map(Book::title).toList();
        assertEquals(List.of("A", "b", "C"), titles);
    }

    @Test
    @DisplayName("stats возвращает количество, самую старую, новую книгу и топ-3 авторов")
    void stats_reportsExpectedShape() {
        LibraryStats empty = service.stats();
        assertEquals(0, empty.totalCount());
        assertTrue(empty.oldest().isEmpty());
        assertTrue(empty.newest().isEmpty());
        assertTrue(empty.topAuthors().isEmpty());

        service.addBook("B1", "A", 2001);
        service.addBook("B2", "A", 2010);
        service.addBook("B3", "B", 1995);
        service.addBook("B4", "B", 2022);
        service.addBook("B5", "C", 2015);
        service.addBook("B6", "D", 2018);

        LibraryStats s = service.stats();
        assertEquals(6, s.totalCount());
        assertEquals(1995, s.oldest().orElseThrow().year());
        assertEquals(2022, s.newest().orElseThrow().year());

        List<AuthorCount> top = s.topAuthors();
        assertEquals(3, top.size());
        assertEquals(2, top.get(0).count());
        assertEquals(2, top.get(1).count());
        assertEquals(1, top.get(2).count());
        assertEquals("A", top.get(0).author());
        assertEquals("B", top.get(1).author());
        assertEquals("C", top.get(2).author());
    }
}
