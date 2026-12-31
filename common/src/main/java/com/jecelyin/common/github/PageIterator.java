package com.jecelyin.common.github;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;

import static com.jecelyin.common.github.IGitHubConstants.PARAM_PAGE;

public class PageIterator<V> implements Iterator<Collection<V>>,
        Iterable<Collection<V>> {

    protected final PagedRequest<V> request;

    protected final GitHubClient client;

    protected int nextPage;

    protected int lastPage;

    protected String next;

    protected String last;

    public PageIterator(PagedRequest<V> request, GitHubClient client) {
        this.request = request;
        this.client = client;
        next = request.getUri();
        nextPage = parsePageNumber(next);
    }

    protected int parsePageNumber(String uri) {
        if (uri == null || uri.length() == 0)
            return -1;
        final URI parsed;
        try {
            parsed = new URI(uri);
        } catch (URISyntaxException e) {
            return -1;
        }
        final String param = UrlUtils.getParam(parsed, PARAM_PAGE);
        if (param == null || param.length() == 0)
            return -1;
        try {
            return Integer.parseInt(param);
        } catch (NumberFormatException nfe) {
            return -1;
        }
    }

    public int getNextPage() {
        return nextPage;
    }

    public int getLastPage() {
        return lastPage;
    }

    public String getNextUri() {
        return next;
    }

    public String getLastUri() {
        return last;
    }

    public boolean hasNext() {
        return nextPage == 0 || next != null;
    }

    public void remove() {
        throw new UnsupportedOperationException("Remove not supported"); 
    }

    @SuppressWarnings("unchecked")
    public Collection<V> next() {
        if (!hasNext())
            throw new NoSuchElementException();
        if (next != null)
            if (nextPage < 1)
                request.setUri(next);
            else
                try {
                    request.setUri(new URL(next).getFile());
                } catch (MalformedURLException e) {
                    request.setUri(next);
                }

        GitHubResponse response;
        try {
            response = client.get(request);
        } catch (IOException e) {
            throw new NoSuchPageException(e);
        }
        Collection<V> resources = null;
        Object body = response.getBody();
        if (body != null)
            if (body instanceof Collection)
                resources = (Collection<V>) body;

            else
                resources = (Collection<V>) Collections.singletonList(body);
        if (resources == null)
            resources = Collections.emptyList();
        nextPage++;
        next = response.getNext();
        nextPage = parsePageNumber(next);
        last = response.getLast();
        lastPage = parsePageNumber(last);
        return resources;
    }

    public PagedRequest<V> getRequest() {
        return request;
    }

    public Iterator<Collection<V>> iterator() {
        return this;
    }
}
