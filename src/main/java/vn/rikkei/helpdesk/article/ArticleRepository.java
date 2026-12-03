package vn.rikkei.helpdesk.article;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    List<Article> findByCategoryOrderByIdAsc(String category);

    List<Article> findAllByOrderByIdAsc();
}
