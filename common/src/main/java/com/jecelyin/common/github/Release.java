package com.jecelyin.common.github;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public class Release implements Serializable {

    private static final long serialVersionUID = 1L;

    private String url;

    private String htmlUrl;

    private String assetsUrl;

    private String uploadUrl;

    private String tarballUrl;

    private String zipballUrl;

    private long id;

    private String tagName;

    private String targetCommitish;

    private String name;

    private String body;

    private boolean isDraft;

    private boolean isPrerelease;

    private Date createdAt;

    private Date publishedAt;

    private List<Assets> assets;

    public static class Assets {
        private String url;
        private String name;
        private int size;
        private String state; 
        private String browser_download_url;

        public String getBrowser_download_url() {
            return browser_download_url;
        }

        public void setBrowser_download_url(String browser_download_url) {
            this.browser_download_url = browser_download_url;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getSize() {
            return size;
        }

        public void setSize(int size) {
            this.size = size;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }

    public String getUrl() {
        return url;
    }

    public Release setUrl(String url) {
        this.url = url;
        return this;
    }

    public String getHtmlUrl() {
        return htmlUrl;
    }

    public Release setHtmlUrl(String htmlUrl) {
        this.htmlUrl = htmlUrl;
        return this;
    }

    public String getAssetsUrl() {
        return assetsUrl;
    }

    public Release setAssetsUrl(String assetsUrl) {
        this.assetsUrl = assetsUrl;
        return this;
    }

    public String getUploadUrl() {
        return uploadUrl;
    }

    public Release setUploadUrl(String uploadUrl) {
        this.uploadUrl = uploadUrl;
        return this;
    }

    public String getTarballUrl() {
        return tarballUrl;
    }

    public Release setTarballUrl(String tarballUrl) {
        this.tarballUrl = tarballUrl;
        return this;
    }

    public String getZipballUrl() {
        return zipballUrl;
    }

    public Release setZipballUrl(String zipballUrl) {
        this.zipballUrl = zipballUrl;
        return this;
    }

    public long getId() {
        return id;
    }

    public Release setId(long id) {
        this.id = id;
        return this;
    }

    public String getTagName() {
        return tagName;
    }

    public Release setTagName(String tagName) {
        this.tagName = tagName;
        return this;
    }

    public String getTargetCommitish() {
        return targetCommitish;
    }

    public Release setTargetCommitish(String targetCommitish) {
        this.targetCommitish = targetCommitish;
        return this;
    }

    public String getName() {
        return name;
    }

    public Release setName(String name) {
        this.name = name;
        return this;
    }

    public String getBody() {
        return body;
    }

    public Release setBody(String body) {
        this.body = body;
        return this;
    }

    public boolean isDraft() {
        return isDraft;
    }

    public Release setDraft(boolean isDraft) {
        this.isDraft = isDraft;
        return this;
    }

    public boolean isPrerelease() {
        return isPrerelease;
    }

    public Release setPrerelease(boolean isPrerelease) {
        this.isPrerelease = isPrerelease;
        return this;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Release setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public Date getPublishedAt() {
        return publishedAt;
    }

    public Release setPublishedAt(Date publishedAt) {
        this.publishedAt = publishedAt;
        return this;
    }

    public List<Assets> getAssets() {
        return assets;
    }

    public void setAssets(List<Assets> assets) {
        this.assets = assets;
    }
}
