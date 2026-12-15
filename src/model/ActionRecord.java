package model;

public class ActionRecord {
    private String actionType;    // e.g., "PLACE_ORDER", "COMPLETE_ORDER", "UPDATE_STOCK"
    private String referenceId;   // orderId or itemId affected
    private String previousValue; // snapshot value needed to revert the action

    public ActionRecord(String actionType, String referenceId, String previousValue) {
        this.actionType = actionType;
        this.referenceId = referenceId;
        this.previousValue = previousValue;
    }

    public String getActionType() { return actionType; }
    public String getReferenceId() { return referenceId; }
    public String getPreviousValue() { return previousValue; }

    @Override
    public String toString() {
        return "[" + actionType + "] Ref: " + referenceId + " (Prev: " + previousValue + ")";
    }
}