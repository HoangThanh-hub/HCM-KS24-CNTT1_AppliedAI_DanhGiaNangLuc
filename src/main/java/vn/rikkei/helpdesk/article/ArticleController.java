package vn.rikkei.helpdesk.article;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    public record ArticleResponse(Long id, String title, String category, String content) {
    }

    private final ArticleRepository articleRepository;

    public ArticleController(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    @GetMapping
    public List<ArticleResponse> list(@RequestParam(required = false) String category) {
        List<Article> ds = category == null ? articleRepository.findAllByOrderByIdAsc()
                : articleRepository.findByCategoryOrderByIdAsc(category.toUpperCase());
        return ds.stream().map(a -> new ArticleResponse(a.getId(), a.getTitle(), a.getCategory(), a.getContent())).toList();
    }
}
