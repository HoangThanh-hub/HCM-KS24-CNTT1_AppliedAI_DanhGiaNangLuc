package vn.rikkei.helpdesk.ai;

import java.util.List;

public record TriageResponse(String category, String priority, List<RelatedArticle> articles,
                             String replyDraft, boolean needsReview, String model) {

    public record RelatedArticle(Long id, String title) {
    }
}
