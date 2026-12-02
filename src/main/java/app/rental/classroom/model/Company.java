package app.rental.classroom.model;

public class Company extends Customer {

    public Company() {}

    public Company(long id, long userId, String name,
                   String email, String phone, String address) {
        super(id, userId, name, email, phone, address);
    }

    @Override
    public CustomerType getCustomerType() {
        return CustomerType.COMPANY;
    }
}
