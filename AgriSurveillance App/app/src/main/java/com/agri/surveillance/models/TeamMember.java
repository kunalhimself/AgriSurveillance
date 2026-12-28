package com.agri.surveillance.models;

public class TeamMember {
    String position;
    String name;
    String role;
    String contribution;
    int imageRes;

    public TeamMember(String position, String name, String role,
                      String contribution, int imageRes) {
        this.position = position;
        this.name = name;
        this.role = role;
        this.contribution = contribution;
        this.imageRes = imageRes;
    }

    public String getPosition() { return position; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getContribution() { return contribution; }
    public int getImageRes() { return imageRes; }
}