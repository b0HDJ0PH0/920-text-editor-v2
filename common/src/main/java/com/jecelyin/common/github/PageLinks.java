package com.jecelyin.common.github;

import static com.jecelyin.common.github.IGitHubConstants.HEADER_LAST;
import static com.jecelyin.common.github.IGitHubConstants.HEADER_LINK;
import static com.jecelyin.common.github.IGitHubConstants.HEADER_NEXT;
import static com.jecelyin.common.github.IGitHubConstants.META_FIRST;
import static com.jecelyin.common.github.IGitHubConstants.META_LAST;
import static com.jecelyin.common.github.IGitHubConstants.META_NEXT;
import static com.jecelyin.common.github.IGitHubConstants.META_PREV;
import static com.jecelyin.common.github.IGitHubConstants.META_REL;

public class PageLinks {

	private static final String DELIM_LINKS = ","; 

	private static final String DELIM_LINK_PARAM = ";"; 

	private String first;
	private String last;
	private String next;
	private String prev;

	public PageLinks(GitHubResponse response) {
		String linkHeader = response.getHeader(HEADER_LINK);
		if (linkHeader != null) {
			String[] links = linkHeader.split(DELIM_LINKS);
			for (String link : links) {
				String[] segments = link.split(DELIM_LINK_PARAM);
				if (segments.length < 2)
					continue;

				String linkPart = segments[0].trim();
				if (!linkPart.startsWith("<") || !linkPart.endsWith(">")) 
					continue;
				linkPart = linkPart.substring(1, linkPart.length() - 1);

				for (int i = 1; i < segments.length; i++) {
					String[] rel = segments[i].trim().split("="); 
					if (rel.length < 2 || !META_REL.equals(rel[0]))
						continue;

					String relValue = rel[1];
					if (relValue.startsWith("\"") && relValue.endsWith("\"")) 
						relValue = relValue.substring(1, relValue.length() - 1);

					if (META_FIRST.equals(relValue))
						first = linkPart;
					else if (META_LAST.equals(relValue))
						last = linkPart;
					else if (META_NEXT.equals(relValue))
						next = linkPart;
					else if (META_PREV.equals(relValue))
						prev = linkPart;
				}
			}
		} else {
			next = response.getHeader(HEADER_NEXT);
			last = response.getHeader(HEADER_LAST);
		}
	}

	public String getFirst() {
		return first;
	}

	public String getLast() {
		return last;
	}

	public String getNext() {
		return next;
	}

	public String getPrev() {
		return prev;
	}
}
