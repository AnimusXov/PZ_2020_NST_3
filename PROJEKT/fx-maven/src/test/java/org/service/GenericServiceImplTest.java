package org.service;

import org.dao.IDao;
import org.entities.SupplyEntity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GenericServiceImplTest {

    @Test
    @SuppressWarnings("unchecked")
    void getAllAndDeleteAllUseTheRightDaoMethods() {
        IDao<SupplyEntity> dao = mock(IDao.class);
        SupplyEntity supply = new SupplyEntity();
        when(dao.list("from org.entities.SupplyEntity", null)).thenReturn(List.of(supply));
        when(dao.executeUpdate("delete from org.entities.SupplyEntity", null)).thenReturn(1);

        GenericServiceImpl<SupplyEntity> service = new GenericServiceImpl<>(SupplyEntity.class, dao);

        assertEquals(List.of(supply), service.getAll());
        assertEquals(1, service.deleteAll());
        verify(dao).executeUpdate("delete from org.entities.SupplyEntity", null);
    }
}
