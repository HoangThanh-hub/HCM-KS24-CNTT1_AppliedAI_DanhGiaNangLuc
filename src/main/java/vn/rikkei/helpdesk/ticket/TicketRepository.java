package vn.rikkei.helpdesk.ticket;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("select t from Ticket t where (:status is null or t.status = :status) "
            + "and (:priority is null or t.priority = :priority)")
    Page<Ticket> search(@Param("status") String status, @Param("priority") String priority, Pageable pageable);

    List<Ticket> findByStatusIn(List<String> statuses);
}
