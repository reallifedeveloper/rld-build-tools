package com.reallifedeveloper.tools.test.database.inmemory;

import static com.reallifedeveloper.tools.test.database.inmemory.AbstractInMemoryCrudRepositoryTest.assertTestEntity;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.reallifedeveloper.tools.test.database.inmemory.AbstractInMemoryCrudRepository.EntityFieldValueFilter;
import com.reallifedeveloper.tools.test.database.inmemory.AbstractInMemoryCrudRepositoryTest.TestEntity;
import com.reallifedeveloper.tools.test.database.inmemory.InMemoryJpaRepositoryTest.TestEntityWithFieldAnnotations;

public class EntityFieldValueFilterTest {

    private static List<TestEntity> entities;

    @BeforeAll
    public static void initClass() {
        TestEntityWithFieldAnnotations te1 = new TestEntityWithFieldAnnotations(1, "foo", null);
        TestEntityWithFieldAnnotations te2 = new TestEntityWithFieldAnnotations(2, "bar", te1);
        TestEntityWithFieldAnnotations te3 = new TestEntityWithFieldAnnotations(3, "baz", te1);
        TestEntityWithFieldAnnotations te4 = new TestEntityWithFieldAnnotations(4, "foo", null);
        entities = List.of(te1, te2, te3, te4);
    }

    @Test
    public void filterOnSingleField() {
        EntityFieldValueFilter<TestEntity> filter = new EntityFieldValueFilter<>(entities, "name");
        List<TestEntity> foundEntities = filter.withValues("foo");
        assertEquals(2, foundEntities.size());
        assertTestEntity(foundEntities.get(0), 1, "foo");
        assertTestEntity(foundEntities.get(1), 4, "foo");
        foundEntities = filter.withValues("bar");
        assertEquals(1, foundEntities.size());
        assertTestEntity(foundEntities.get(0), 2, "bar", entities.get(0));
        foundEntities = filter.withValues("noSuchName");
        assertTrue(foundEntities.isEmpty());
    }

    @Test
    public void filterOnTwoFieldsWithNesting() {
        EntityFieldValueFilter<TestEntity> filter = new EntityFieldValueFilter<>(entities, "name", "testEntity.id");
        List<TestEntity> foundEntities = filter.withValues("bar", 1);
        assertEquals(1, foundEntities.size());
        assertTestEntity(foundEntities.get(0), 2, "bar", entities.get(0));
        foundEntities = filter.withValues("foo", null);
        assertEquals(2, foundEntities.size());
        assertTestEntity(foundEntities.get(0), 1, "foo");
        assertTestEntity(foundEntities.get(1), 4, "foo");
        foundEntities = filter.withValues("foo", 1);
        assertTrue(foundEntities.isEmpty());
    }

    @Test
    public void filterOnUniqueField() {
        EntityFieldValueFilter<TestEntity> filter = new EntityFieldValueFilter<>(entities, "name");
        Optional<TestEntity> optionalEntity = filter.withUniqueValues("bar");
        assertTrue(optionalEntity.isPresent());
        assertTestEntity(optionalEntity.get(), 2, "bar", entities.get(0));
    }

    @Test
    public void filterOnNonExistantUniqueField() {
        EntityFieldValueFilter<TestEntity> filter = new EntityFieldValueFilter<>(entities, "name");
        assertTrue(filter.withUniqueValues("noSuchName").isEmpty());
    }

    @Test
    public void filterOnUniqueFieldWithMultipleEntityMatchesThrowsException() {
        EntityFieldValueFilter<TestEntity> filter = new EntityFieldValueFilter<>(entities, "name");
        Exception e = assertThrows(IllegalArgumentException.class, () -> filter.withUniqueValues("foo"));
        assertEquals("Field(s) [name] with value(s) [foo] are not unique, found 2 entities: [foo, foo]", e.getMessage());
    }

    @Test
    public void withValuesWithIncorrectNumberOfValuesThrowsException() {
        EntityFieldValueFilter<TestEntity> filter = new EntityFieldValueFilter<>(entities, "name", "testEntity.id");
        Exception e = assertThrows(IllegalArgumentException.class, () -> filter.withValues("foo"));
        assertEquals("Different number of fieldNames and values: fieldNames=[name, testEntity.id], values=[foo]", e.getMessage());
    }

    @Test
    @SuppressWarnings("NullAway")
    public void constructorWithNullEntitiesThrowsException() {
        Exception e = assertThrows(IllegalArgumentException.class, () -> new EntityFieldValueFilter<>(null, "foo"));
        assertEquals("Arguments must not be null: entities=null, fieldNames=[foo]", e.getMessage());
    }

    @Test
    @SuppressWarnings("NullAway")
    public void constructorWithNullFieldNamesThrowsException() {
        Exception e = assertThrows(IllegalArgumentException.class, () -> new EntityFieldValueFilter<>(entities, (String[]) null));
        assertEquals("Arguments must not be null: entities=" + entities + ", fieldNames=null", e.getMessage());
    }

    @Test
    @SuppressWarnings("NullAway")
    public void constructorWithNullFieldNameThrowsException() {
        Exception e = assertThrows(IllegalArgumentException.class, () -> new EntityFieldValueFilter<>(entities, "foo", null));
        assertEquals("Field name must not be null: fieldNames=[foo, null]", e.getMessage());
    }
}
