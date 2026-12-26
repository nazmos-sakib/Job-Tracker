package app.application;
public enum ApplicationStatus {
 NOT_APPLIES("Not applies"), PENDING("Pending"), SHORT_LISTED("Short listed"), APPLIED("APPLIED"), INTERVIEW("INTERVIEW"), OFFER("OFFER"), ACCEPTED("ACCEPTED"), REJECTED("REJECTED"), WITHDRAWN("WITHDRAWN");
 private final String label;
 ApplicationStatus(String label){this.label=label;}
 public String getLabel(){return label;}
}
