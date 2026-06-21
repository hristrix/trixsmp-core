package net.trixsmp.menu.settings;

public final class PlayerSettings {

    private boolean publicChat = true;
    private MessageScope privateMessagesScope = MessageScope.FRIENDS_FOLLOWED;
    private boolean serverMessages = true;
    private MessageScope deathMessagesScope = MessageScope.FRIENDS_FOLLOWED;
    private MessageScope advancementMessagesScope = MessageScope.FRIENDS_FOLLOWED;
    private MessageScope joinLeaveMessagesScope = MessageScope.FRIENDS_FOLLOWED;
    private boolean pvp = true;

    public boolean isPublicChat() {
        return publicChat;
    }

    public void setPublicChat(boolean publicChat) {
        this.publicChat = publicChat;
    }

    public MessageScope getPrivateMessagesScope() {
        return privateMessagesScope;
    }

    public void setPrivateMessagesScope(MessageScope scope) {
        this.privateMessagesScope = scope;
    }

    public boolean isServerMessages() {
        return serverMessages;
    }

    public void setServerMessages(boolean serverMessages) {
        this.serverMessages = serverMessages;
    }

    public MessageScope getDeathMessagesScope() {
        return deathMessagesScope;
    }

    public void setDeathMessagesScope(MessageScope scope) {
        this.deathMessagesScope = scope;
    }

    public MessageScope getAdvancementMessagesScope() {
        return advancementMessagesScope;
    }

    public void setAdvancementMessagesScope(MessageScope scope) {
        this.advancementMessagesScope = scope;
    }

    public MessageScope getJoinLeaveMessagesScope() {
        return joinLeaveMessagesScope;
    }

    public void setJoinLeaveMessagesScope(MessageScope scope) {
        this.joinLeaveMessagesScope = scope;
    }

    public boolean isPvp() {
        return pvp;
    }

    public void setPvp(boolean pvp) {
        this.pvp = pvp;
    }
}
