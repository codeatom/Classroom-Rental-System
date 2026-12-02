package app.rental.classroom.model;

public class Individual extends Customer {

    public Individual() {}

    public Individual(long id, long userId, String name,
                      String email, String phone, String address) {
        super(id, userId, name, email, phone, address);
    }

    @Override
    public CustomerType getCustomerType() {
        return CustomerType.INDIVIDUAL;
    }
}
