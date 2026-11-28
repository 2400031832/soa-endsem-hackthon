package com.klef.ms.dto;

public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String role;

    public UserResponse() {}

    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id; private String username; private String email; private String role;
        public Builder id(Long id) { this.id = id; return this; }
        public Builder username(String v) { this.username = v; return this; }
        public Builder email(String v) { this.email = v; return this; }
        public Builder role(String v) { this.role = v; return this; }
        public UserResponse build() {
            UserResponse r = new UserResponse();
            r.id = id; r.username = username; r.email = email; r.role = role; return r;
        }
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; } public void setUsername(String v) { this.username = v; }
    public String getEmail() { return email; } public void setEmail(String v) { this.email = v; }
    public String getRole() { return role; } public void setRole(String v) { this.role = v; }
}
