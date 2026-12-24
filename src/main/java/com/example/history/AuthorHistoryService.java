package com.example.history;

import java.util.List;
import java.util.ArrayList;
import org.springframework.stereotype.Service;

@Service
class AuthorHistoryService {
    private final HackerRankClient client;

    AuthorHistoryService(HackerRankClient client) {
        this.client = client;
    }
    public List<String> getAuthorHistory(String authorName) {
        List<String> history = new ArrayList<>();
        for (Profile profile : client.profiles(authorName)) {

            if (authorName.equals(profile.username()) && hasText(profile.about())) {
                history.add(profile.about());
                break;
            }
        }

          Page<Article> page = client.articles(authorName, 1);
          int lastPage = page.totalPages();
          appendTitles(history, page.data());
          while (page.page() < lastPage) {
              page = client.articles(authorName, page.page() + 1);
              if (page.totalPages() != lastPage) {
                  throw new InvalidPayloadException("Article page count changed");
              }
              appendTitles(history, page.data());
          }
        return history;
    }

    private static void appendTitles(List<String> history, List<Article> articles) {
        for (Article article : articles) {
            String title = article.title();
            if (!hasText(title)) {
                title = article.storyTitle();
            }
            if (hasText(title)) {
                history.add(title);
            }
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}