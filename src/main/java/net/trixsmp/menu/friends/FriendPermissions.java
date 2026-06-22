package net.trixsmp.menu.friends;

public final class FriendPermissions {

    private boolean seeActivity = true;
    private boolean seeTransactions = true;
    private boolean canMessage = true;
    private boolean canTeleportRequest = true;
    private boolean autoAcceptTpa = true;
    private boolean canPayYou = true;

    public boolean isSeeActivity() {
        return seeActivity;
    }

    public void setSeeActivity(boolean seeActivity) {
        this.seeActivity = seeActivity;
    }

    public boolean isSeeTransactions() {
        return seeTransactions;
    }

    public void setSeeTransactions(boolean seeTransactions) {
        this.seeTransactions = seeTransactions;
    }

    public boolean isCanMessage() {
        return canMessage;
    }

    public void setCanMessage(boolean canMessage) {
        this.canMessage = canMessage;
    }

    public boolean isCanTeleportRequest() {
        return canTeleportRequest;
    }

    public void setCanTeleportRequest(boolean canTeleportRequest) {
        this.canTeleportRequest = canTeleportRequest;
    }

    public boolean isAutoAcceptTpa() {
        return autoAcceptTpa;
    }

    public void setAutoAcceptTpa(boolean autoAcceptTpa) {
        this.autoAcceptTpa = autoAcceptTpa;
    }

    public boolean isCanPayYou() {
        return canPayYou;
    }

    public void setCanPayYou(boolean canPayYou) {
        this.canPayYou = canPayYou;
    }
}
