package com.example.history;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.util.List;
import org.junit.jupiter.api.Test;

class AuthorHistoryServiceTests {

	@Test
	void keepsBioAndOrderedTitlesAcrossTwoPages() {
		var client = mock(HackerRankClient.class);
		var service = new AuthorHistoryService(client);
		String bio = " <p>Builds things.</p>";
		when(client.profiles("rhea"))
			.thenReturn(List.of(
				new Profile("someone-else", "Wrong bio"),
				new Profile("rhea", bio),
				new Profile("rhea", "Second bio")
			));
		when(client.articles("rhea", 1)).thenReturn(new Page<>(1, 2, List.of(
			new Article("First", "Ignored"),
			new Article(null, "Fallback"),
			new Article(" ", null)
		)));
		when(client.articles("rhea", 2)).thenReturn(new Page<>(2, 2, List.of(
			new Article("First", null),
			new Article(" ", "Only on page 2")
		)));
		var history = service.getAuthorHistory("rhea");
		assertEquals(List.of(bio,"First", "Fallback", "First", "Only on page 2"), history);
		var calls= inOrder(client);
		calls.verify(client).profiles("rhea");
		calls.verify(client).articles("rhea", 1);
		calls.verify(client).articles("rhea", 2);
		verifyNoMoreInteractions(client);
	}

}

