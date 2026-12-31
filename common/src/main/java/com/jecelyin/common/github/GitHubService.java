package com.jecelyin.common.github;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.jecelyin.common.github.PagedRequest.PAGE_FIRST;
import static com.jecelyin.common.github.PagedRequest.PAGE_SIZE;

public abstract class GitHubService {

    public static final String ACCEPT_RAW = "application/vnd.github.v3.raw+json"; 

    public static final String ACCEPT_HTML = "application/vnd.github.v3.html+json"; 

    public static final String ACCEPT_TEXT = "application/vnd.github.v3.text+json"; 

    public static final String ACCEPT_FULL = "application/vnd.github.v3.full+json"; 

    public static final String ACCEPT_PREVIEW_IRONMAN = "application/vnd.github.ironman-preview+json"; 

    public static final String ACCEPT_PREVIEW_LOKI = "application/vnd.github.loki-preview+json"; 

    public static final String ACCEPT_PREVIEW_DRAX = "application/vnd.github.drax-preview+json"; 

    protected final GitHubClient client;

    public GitHubService() {
        this(new GitHubClient());
    }

    public GitHubService(GitHubClient client) {
        if (client == null)
            throw new IllegalArgumentException("Client cannot be null"); 
        this.client = client;
    }

    public GitHubClient getClient() {
        return client;
    }

    protected <V> PagedRequest<V> createPagedRequest() {
        return createPagedRequest(PAGE_FIRST, PAGE_SIZE);
    }

    protected <V> PagedRequest<V> createPagedRequest(int start, int size) {
        return new PagedRequest<V>(start, size);
    }

    protected <V> PageIterator<V> createPageIterator(PagedRequest<V> request) {
        return new PageIterator<V>(request, client);
    }

    protected <V> List<V> getAll(PagedRequest<V> request) throws IOException {
        return getAll(createPageIterator(request));
    }

    protected <V> List<V> getAll(PageIterator<V> iterator) throws IOException {
        List<V> elements = new ArrayList<V>();
        try {
            while (iterator.hasNext())
                elements.addAll(iterator.next());
        } catch (NoSuchPageException pageException) {
            throw pageException.getCause();
        }
        return elements;
    }

    protected GitHubService verifyRepository(String user, String repository) {
        if (user == null)
            throw new IllegalArgumentException("User cannot be null"); 
        if (user.length() == 0)
            throw new IllegalArgumentException("User cannot be empty"); 
        if (repository == null)
            throw new IllegalArgumentException("Repository cannot be null"); 
        if (repository.length() == 0)
            throw new IllegalArgumentException("Repository cannot be empty"); 
        return this;
    }

    protected String getActionUrl(String action) {
        String repoId = IGitHubConstants.REPO_USER + '/' + IGitHubConstants.REPO_NAME;

        StringBuilder uri = new StringBuilder(IGitHubConstants.SEGMENT_REPOS);
        uri.append('/').append(repoId);
        uri.append(action);

        return uri.toString();
    }
}
