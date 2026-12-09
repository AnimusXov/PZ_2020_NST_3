package org.main;

import org.entities.DepartmentsEntity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Tests the "task done" logic (moving a task to the next department).
 */
class TasksControllerTest {

    private static DepartmentsEntity dep(int id) {
        DepartmentsEntity dep = new DepartmentsEntity();
        dep.setDepId(id);
        dep.setDep_name("Dep" + id);
        return dep;
    }

    @Test
    void movesToNextDepartmentById() {
        DepartmentsEntity d1 = dep(1), d2 = dep(2), d5 = dep(5);
        // unordered input, with a gap in the ids
        List<DepartmentsEntity> all = List.of(d5, d1, d2);
        assertSame(d2, TasksController.nextDepartment(all, d1));
        assertSame(d5, TasksController.nextDepartment(all, d2));
    }

    @Test
    void wrapsAroundAfterLastDepartment() {
        DepartmentsEntity d1 = dep(1), d2 = dep(2);
        assertSame(d1, TasksController.nextDepartment(List.of(d1, d2), d2));
    }

    @Test
    void taskWithoutDepartmentGoesToFirst() {
        DepartmentsEntity d1 = dep(1), d2 = dep(2);
        assertSame(d1, TasksController.nextDepartment(List.of(d2, d1), null));
    }

    @Test
    void noDepartments() {
        assertNull(TasksController.nextDepartment(List.of(), dep(1)));
    }

    @Test
    void departmentIdsAreNotModified() {
        DepartmentsEntity d1 = dep(1), d2 = dep(2);
        TasksController.nextDepartment(List.of(d1, d2), d1);
        // the old implementation changed the primary key of the current department
        org.junit.jupiter.api.Assertions.assertEquals(1, d1.getDepId());
        org.junit.jupiter.api.Assertions.assertEquals(2, d2.getDepId());
    }
}
