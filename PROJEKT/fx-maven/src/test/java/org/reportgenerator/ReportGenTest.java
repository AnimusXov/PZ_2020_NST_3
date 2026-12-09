package org.reportgenerator;

import org.entities.DepartmentsEntity;
import org.entities.EmployeeEntity;
import org.entities.SupplyEntity;
import org.entities.TaskEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.service.IGenericService;
import org.utils.ServiceUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Report generation with mocked services (no database) writing to a temporary file.
 */
class ReportGenTest {

    @TempDir
    Path tempDir;

    private ServiceUtils serviceUtils;
    private DepartmentsEntity slusarnia;
    private DepartmentsEntity spawalnia;
    private TaskEntity highWaiting;
    private TaskEntity lowWaiting;
    private TaskEntity highInProgress;

    private static DepartmentsEntity dep(int id, String name) {
        DepartmentsEntity dep = new DepartmentsEntity();
        dep.setDepId(id);
        dep.setDep_name(name);
        return dep;
    }

    private static TaskEntity task(String name, String priority, String status, DepartmentsEntity dep) {
        TaskEntity task = new TaskEntity();
        task.setName(name);
        task.setIndex("IDX-" + name);
        task.setQuantity((short) 10);
        task.setDone((short) 1);
        task.setPiority(priority);
        task.setStatus(status);
        task.setDepartament(dep);
        return task;
    }

    @BeforeEach
    void setUp() {
        serviceUtils = mock(ServiceUtils.class);
        slusarnia = dep(1, "Ślusarnia");
        spawalnia = dep(2, "Spawalnia");
        highWaiting = task("A", "Wysoki", "Oczekujący", slusarnia);
        lowWaiting = task("B", "Niski", "Oczekujący", spawalnia);
        // status padded with spaces as in old data (character(12) column)
        highInProgress = task("C", "Wysoki", "W Realizacji  ", slusarnia);
    }

    private List<TaskEntity> all() {
        return List.of(highWaiting, lowWaiting, highInProgress);
    }

    @Test
    void filterByPriorityUsesPriority() {
        List<TaskEntity> result = ReportGen.filterTasks(all(), "Wysoki", "Oczekujący", null,
                true, false, false);
        assertEquals(List.of(highWaiting, highInProgress), result);
    }

    @Test
    void filterByStatusUsesStatus() {
        List<TaskEntity> result = ReportGen.filterTasks(all(), "Wysoki", "W Realizacji", null,
                false, true, false);
        assertEquals(List.of(highInProgress), result);
    }

    @Test
    void filterByDepartmentAndPriority() {
        List<TaskEntity> result = ReportGen.filterTasks(all(), "Niski", "", spawalnia,
                true, false, true);
        assertEquals(List.of(lowWaiting), result);
    }

    @Test
    void filterHandlesMissingValues() {
        TaskEntity noData = task("D", null, null, null);
        List<TaskEntity> result = ReportGen.filterTasks(List.of(noData), "Wysoki", "Oczekujący", slusarnia,
                true, true, true);
        assertTrue(result.isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void generatesFullReport() throws Exception {
        IGenericService<TaskEntity> taskService = mock(IGenericService.class);
        IGenericService<EmployeeEntity> employeeService = mock(IGenericService.class);
        IGenericService<SupplyEntity> supplyService = mock(IGenericService.class);
        when(taskService.getAll()).thenReturn(all());

        EmployeeEntity employee = new EmployeeEntity();
        employee.setName("Jan");
        employee.setSurname("Kowalski");
        employee.setDepartament(slusarnia);
        when(employeeService.getAll()).thenReturn(List.of(employee));

        SupplyEntity supply = new SupplyEntity();
        supply.setName("69WK");
        supply.setMetallicMaterials(1);
        supply.setWoodenMaterials(2);
        supply.setComposites(3);
        supply.setMarble(4);
        supply.setStoneMaterials(5);
        when(supplyService.getAll()).thenReturn(List.of(supply));

        when(serviceUtils.getEmployeeService()).thenReturn(employeeService);
        when(serviceUtils.getSupplyService()).thenReturn(supplyService);

        Path target = tempDir.resolve("Raport.pdf");
        ReportGen reportGen = new ReportGen(serviceUtils);
        try (DocTemplate doc = new DocTemplate(target.toString())) {
            doc.getDoc().add(doc.getTitle());
            reportGen.parameterizedArrayGenerator(taskService, "Wysoki", "", slusarnia,
                    true, false, true, doc);
            reportGen.employeeToTableConverter(doc, true);
            reportGen.WarehouseTableGenerator(doc);
        }
        assertTrue(Files.size(target) > 1000);
    }
}
