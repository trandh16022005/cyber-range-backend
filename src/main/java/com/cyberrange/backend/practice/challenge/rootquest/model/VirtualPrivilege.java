package com.cyberrange.backend.practice.challenge.rootquest.model;

public enum VirtualPrivilege {

    USER("student", 1000, "$"),
    ROOT("root", 0, "#");

    private final String username;
    private final int uid;
    private final String promptSymbol;

    VirtualPrivilege(
            String username,
            int uid,
            String promptSymbol
    ) {
        this.username = username;
        this.uid = uid;
        this.promptSymbol = promptSymbol;
    }

    public String getUsername() {
        return username;
    }

    public int getUid() {
        return uid;
    }

    public String getPromptSymbol() {
        return promptSymbol;
    }
}