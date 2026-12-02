package app.rental.classroom.model;

/**
 * Base class for company and individual customers.
 */
public abstract class Customer {
    private long id;
    private long userId;
    private String name;
    private String email;
    private String phone;
    private String address;

    public Customer() {}

    public Customer(long id, long userId, String name,
                    String email, String phone, String address) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }

    public abstract CustomerType getCustomerType();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String toString() {
        return "Customer ID: " + id +
                ", Name: " + name +
                ", Email: " + email +
                ", Phone: " + phone +
                ", Type: " + getCustomerType();
    }
}
