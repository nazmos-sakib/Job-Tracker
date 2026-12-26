package app.application;
public enum ApplicationMethod {
 LINKED_IN("Linked-IN"), INDEED("Indeed"), STEPSTONE("Stepstone"), SELF_PORTAL("Self-Portal"), LINKEDIN_EASY_APPLY("linkked-in Easy apply"), GLASS_DOOR("Glass Door"), EMAIL("Email"), OTHER("Other");
 private final String label;
 ApplicationMethod(String label){this.label=label;}
 public String getLabel(){return label;}
}
