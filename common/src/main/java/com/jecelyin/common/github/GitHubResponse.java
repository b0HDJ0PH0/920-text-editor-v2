package com.jecelyin.common.github;

import java.net.HttpURLConnection;

public class GitHubResponse {

	protected final HttpURLConnection response;

	protected final Object body;

	protected PageLinks links;

	public GitHubResponse(HttpURLConnection response, Object body) {
		this.response = response;
		this.body = body;
	}

	public String getHeader(String name) {
		return response.getHeaderField(name);
	}

	protected PageLinks getLinks() {
		if (links == null)
			links = new PageLinks(this);
		return links;
	}

	public String getFirst() {
		return getLinks().getFirst();
	}

	public String getPrevious() {
		return getLinks().getPrev();
	}

	public String getNext() {
		return getLinks().getNext();
	}

	public String getLast() {
		return getLinks().getLast();
	}

	public Object getBody() {
		return body;
	}
}
