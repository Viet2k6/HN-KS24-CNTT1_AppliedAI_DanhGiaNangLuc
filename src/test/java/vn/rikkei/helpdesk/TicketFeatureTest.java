package vn.rikkei.helpdesk;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.helpdesk.ticket.Ticket;
import vn.rikkei.helpdesk.ticket.TicketRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TicketFeatureTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TicketRepository ticketRepository;

    private Ticket saveTicket(String subject, String priority, String status, LocalDateTime createdAt) {
        Ticket t = new Ticket();
        t.setCustomerEmail("khach@example.com");
        t.setSubject(subject);
        t.setBody("Noi dung chi tiet");
        t.setPriority(priority);
        t.setStatus(status);
        t.setCreatedAt(createdAt);
        return ticketRepository.saveAndFlush(t);
    }

    @Test
    void phanCong_openChuyenInProgress_doiNguoiPhuTrach_vaLuuChuThuong() throws Exception {
        Ticket open = saveTicket("Can phan cong", "HIGH", "OPEN", LocalDateTime.now().minusHours(1));

        mvc.perform(post("/api/tickets/" + open.getId() + "/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "assignee": "CS5@HelpDesk.VN" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.assignee").value("cs5@helpdesk.vn"));

        mvc.perform(post("/api/tickets/" + open.getId() + "/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "assignee": "CS9@HelpDesk.VN" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.assignee").value("cs9@helpdesk.vn"));
    }

    @Test
    void phanCong_loi400_404_va409InvalidState() throws Exception {
        Ticket open = saveTicket("Test 400", "MEDIUM", "OPEN", LocalDateTime.now().minusHours(1));
        Ticket resolved = saveTicket("Test 409", "MEDIUM", "RESOLVED", LocalDateTime.now().minusHours(10));
        Ticket closed = saveTicket("Test 409 closed", "LOW", "CLOSED", LocalDateTime.now().minusHours(20));

        mvc.perform(post("/api/tickets/" + open.getId() + "/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "assignee": "khong-phai-email" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.details[0].field").value("assignee"));

        mvc.perform(post("/api/tickets/999999/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "assignee": "cs1@helpdesk.vn" }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));

        mvc.perform(post("/api/tickets/" + resolved.getId() + "/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "assignee": "cs1@helpdesk.vn" }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INVALID_STATE"));

        mvc.perform(post("/api/tickets/" + closed.getId() + "/assign")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "assignee": "cs1@helpdesk.vn" }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("INVALID_STATE"));
    }

    @Test
    void slaBreaches_dungTapTreVaSapXepTheoMucTreGiamDan() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        Ticket t1 = saveTicket("Urgent tre 100h", "URGENT", "OPEN", now.minusHours(104).minusMinutes(30));
        Ticket t2 = saveTicket("High tre 50h", "HIGH", "IN_PROGRESS", now.minusHours(74).minusMinutes(10));
        Ticket t3 = saveTicket("Resolved khong tinh", "URGENT", "RESOLVED", now.minusHours(200));
        Ticket t4 = saveTicket("Low chua tre", "LOW", "OPEN", now.minusHours(10));

        MvcResult res = mvc.perform(get("/api/tickets/sla-breaches"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode arr = objectMapper.readTree(res.getResponse().getContentAsString());
        assertTrue(arr.isArray());
        assertTrue(arr.size() >= 2);
        assertEquals(t1.getId(), arr.get(0).get("id").asLong());
        assertEquals(4, arr.get(0).get("slaHours").asInt());
        assertTrue(arr.get(0).get("hoursOpen").asLong() >= 104);

        boolean foundT2 = false;
        for (int i = 0; i < arr.size(); i++) {
            long id = arr.get(i).get("id").asLong();
            assertNotEquals(t3.getId(), id);
            assertNotEquals(t4.getId(), id);
            if (id == t2.getId()) {
                foundT2 = true;
                assertEquals(24, arr.get(i).get("slaHours").asInt());
            }
            if (i < arr.size() - 1) {
                long curOverdue = arr.get(i).get("hoursOpen").asLong() - arr.get(i).get("slaHours").asLong();
                long nextOverdue = arr.get(i + 1).get("hoursOpen").asLong() - arr.get(i + 1).get("slaHours").asLong();
                long nextId = arr.get(i + 1).get("id").asLong();
                assertTrue(curOverdue > nextOverdue || (curOverdue == nextOverdue && id < nextId));
            }
        }
        assertTrue(foundT2);
    }

    @Test
    void stats_du4KhoaMoiNhomVaTongKhop() throws Exception {
        MvcResult res = mvc.perform(get("/api/tickets/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.byStatus.OPEN").isNumber())
                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").isNumber())
                .andExpect(jsonPath("$.byStatus.RESOLVED").isNumber())
                .andExpect(jsonPath("$.byStatus.CLOSED").isNumber())
                .andExpect(jsonPath("$.byPriority.LOW").isNumber())
                .andExpect(jsonPath("$.byPriority.MEDIUM").isNumber())
                .andExpect(jsonPath("$.byPriority.HIGH").isNumber())
                .andExpect(jsonPath("$.byPriority.URGENT").isNumber())
                .andReturn();

        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        long total = root.get("total").asLong();
        long sumStatus = root.get("byStatus").get("OPEN").asLong()
                + root.get("byStatus").get("IN_PROGRESS").asLong()
                + root.get("byStatus").get("RESOLVED").asLong()
                + root.get("byStatus").get("CLOSED").asLong();
        long sumPriority = root.get("byPriority").get("LOW").asLong()
                + root.get("byPriority").get("MEDIUM").asLong()
                + root.get("byPriority").get("HIGH").asLong()
                + root.get("byPriority").get("URGENT").asLong();
        assertEquals(total, sumStatus);
        assertEquals(total, sumPriority);
    }
}
