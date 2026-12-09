package org.dao;

import org.entities.TaskEntity;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the DAO using a mocked Hibernate session (no database needed).
 */
class GenericDAOImplTest {

    private Session session;
    private Transaction tx;
    private Query<Object> query;
    private GenericDAOImpl<TaskEntity> dao;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        SessionFactory factory = mock(SessionFactory.class);
        session = mock(Session.class);
        tx = mock(Transaction.class);
        query = mock(Query.class);
        when(factory.getCurrentSession()).thenReturn(session);
        when(session.beginTransaction()).thenReturn(tx);
        when(session.createQuery(anyString())).thenReturn(query);
        when(tx.isActive()).thenReturn(true);
        dao = new GenericDAOImpl<>(TaskEntity.class, factory);
    }

    @Test
    void sessionFactoryIsRequired() {
        assertThrows(IllegalArgumentException.class, () -> new GenericDAOImpl<>(TaskEntity.class, null));
    }

    @Test
    void listRunsQueryWithParameters() {
        TaskEntity task = new TaskEntity();
        when(query.list()).thenReturn(List.of(task));

        // a select that merely mentions "update" used to return null
        List<TaskEntity> result = dao.list("from TaskEntity t where t.status = :updated", Map.of("updated", "x"));

        assertEquals(List.of(task), result);
        verify(query).setParameter("updated", "x");
        verify(tx).commit();
    }

    @Test
    void executeUpdateActuallyExecutes() {
        when(query.executeUpdate()).thenReturn(3);

        int rows = dao.executeUpdate("delete from TaskEntity", null);

        assertEquals(3, rows);
        verify(query).executeUpdate();
        verify(tx).commit();
    }

    @Test
    void failedWriteIsRolledBack() {
        TaskEntity task = new TaskEntity();
        doThrow(new IllegalStateException("db down")).when(session).update(task);

        assertThrows(IllegalStateException.class, () -> dao.update(task));

        verify(tx).rollback();
        verify(tx, never()).commit();
    }

    @Test
    void failedQueryIsRolledBack() {
        when(query.list()).thenThrow(new IllegalStateException("bad query"));

        assertThrows(IllegalStateException.class, () -> dao.list("from TaskEntity", null));

        verify(tx).rollback();
    }

    @Test
    void saveReturnsSavedObject() {
        TaskEntity task = new TaskEntity();
        assertSame(task, dao.save(task));
        verify(session).save(task);
        verify(tx).commit();
    }

    @Test
    void deleteCommits() {
        TaskEntity task = new TaskEntity();
        dao.delete(task);
        verify(session).delete(task);
        verify(tx).commit();
    }
}
