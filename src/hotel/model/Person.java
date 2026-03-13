package hotel.model;


public abstract class Person {

    private String id;
    private String fullName;
    private String phone;
    private String email;

    public Person() {
    }

    public Person(String id, String fullName, String phone, String email) {
        this.id = id;
        setFullName(fullName);
        setPhone(phone);
        setEmail(email);
    }

    public abstract String getRole();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }
        this.fullName = fullName.trim();
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.matches("^[+]?[0-9\\-\\s]{7,15}$")) {
            throw new IllegalArgumentException(
                "Invalid phone number. Use digits, hyphens, spaces (7-15 chars). Optional leading +.");
        }
        this.phone = phone.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.matches("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        this.email = email.trim().toLowerCase();
    }

    @Override
    public String toString() {
        return getRole() + ": " + fullName + " (" + id + ")";
    }
}
