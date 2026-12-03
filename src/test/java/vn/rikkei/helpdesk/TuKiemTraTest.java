package vn.rikkei.helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tự kiểm tra môi trường: chạy được 2 test này nghĩa là JDK, Gradle, H2 đã sẵn sàng.
 * Không sửa, không xoá tệp này. Test của bạn viết ở tệp khác.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TuKiemTraTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void apiCoSanChayDuoc() throws Exception {
        mvc.perform(get("/api/tickets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject").value("Không đăng nhập được"));
    }

    @Test
    void loiKhongTimThayDungDinhDangChung() throws Exception {
        mvc.perform(get("/api/tickets/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }
}
