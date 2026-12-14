package com.contactlist.models;

/**
 * Strongly typed model representing a parameterized contact dataset with
 * initial creation values and update values.
 */
public class ContactData {

    private String datasetKey;
    private String firstName;
    private String lastName;
    private String birthdate;
    private String email;
    private String phone;
    private String street1;
    private String street2;
    private String city;
    private String stateProvince;
    private String postalCode;
    private String country;

    private String updFirstName;
    private String updLastName;
    private String updBirthdate;
    private String updEmail;
    private String updPhone;
    private String updStreet1;
    private String updStreet2;
    private String updCity;
    private String updStateProvince;
    private String updPostalCode;
    private String updCountry;

    /**
     * Default constructor required by Jackson deserialization.
     */
    public ContactData() {
    }

    /**
     * Creates an isolated copy with a runtime-unique suffix applied to names and emails
     * so parallel scenarios sharing an account never match each other's rows.
     *
     * @param suffix short alphanumeric suffix
     * @return new isolated {@link ContactData} instance
     */
    public ContactData withUniqueSuffix(String suffix) {
        ContactData copy = new ContactData();
        copy.datasetKey = this.datasetKey;
        copy.firstName = appendSuffix(this.firstName, suffix);
        copy.lastName = appendSuffix(this.lastName, suffix);
        copy.birthdate = this.birthdate;
        copy.email = injectEmailSuffix(this.email, suffix);
        copy.phone = this.phone;
        copy.street1 = this.street1;
        copy.street2 = this.street2;
        copy.city = this.city;
        copy.stateProvince = this.stateProvince;
        copy.postalCode = this.postalCode;
        copy.country = this.country;

        copy.updFirstName = appendSuffix(this.updFirstName, suffix);
        copy.updLastName = appendSuffix(this.updLastName, suffix);
        copy.updBirthdate = this.updBirthdate;
        copy.updEmail = injectEmailSuffix(this.updEmail, suffix);
        copy.updPhone = this.updPhone;
        copy.updStreet1 = this.updStreet1;
        copy.updStreet2 = this.updStreet2;
        copy.updCity = this.updCity;
        copy.updStateProvince = this.updStateProvince;
        copy.updPostalCode = this.updPostalCode;
        copy.updCountry = this.updCountry;
        return copy;
    }

    private static String appendSuffix(String value, String suffix) {
        if (value == null || value.isBlank()) {
            return value;
        }
        // Contact List API enforces a 20-character maximum on firstName and lastName.
        String candidate = value + "_" + suffix;
        return candidate.length() <= 20 ? candidate : candidate.substring(0, 20);
    }

    private static String injectEmailSuffix(String emailValue, String suffix) {
        if (emailValue == null || !emailValue.contains("@")) {
            return emailValue;
        }
        int atIndex = emailValue.indexOf('@');
        return emailValue.substring(0, atIndex) + "+" + suffix + emailValue.substring(atIndex);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getUpdatedFullName() {
        return updFirstName + " " + updLastName;
    }

    public String getDatasetKey() {
        return datasetKey;
    }

    public void setDatasetKey(String datasetKey) {
        this.datasetKey = datasetKey;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(String birthdate) {
        this.birthdate = birthdate;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStreet1() {
        return street1;
    }

    public void setStreet1(String street1) {
        this.street1 = street1;
    }

    public String getStreet2() {
        return street2;
    }

    public void setStreet2(String street2) {
        this.street2 = street2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getStateProvince() {
        return stateProvince;
    }

    public void setStateProvince(String stateProvince) {
        this.stateProvince = stateProvince;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getUpdFirstName() {
        return updFirstName;
    }

    public void setUpdFirstName(String updFirstName) {
        this.updFirstName = updFirstName;
    }

    public String getUpdLastName() {
        return updLastName;
    }

    public void setUpdLastName(String updLastName) {
        this.updLastName = updLastName;
    }

    public String getUpdBirthdate() {
        return updBirthdate;
    }

    public void setUpdBirthdate(String updBirthdate) {
        this.updBirthdate = updBirthdate;
    }

    public String getUpdEmail() {
        return updEmail;
    }

    public void setUpdEmail(String updEmail) {
        this.updEmail = updEmail;
    }

    public String getUpdPhone() {
        return updPhone;
    }

    public void setUpdPhone(String updPhone) {
        this.updPhone = updPhone;
    }

    public String getUpdStreet1() {
        return updStreet1;
    }

    public void setUpdStreet1(String updStreet1) {
        this.updStreet1 = updStreet1;
    }

    public String getUpdStreet2() {
        return updStreet2;
    }

    public void setUpdStreet2(String updStreet2) {
        this.updStreet2 = updStreet2;
    }

    public String getUpdCity() {
        return updCity;
    }

    public void setUpdCity(String updCity) {
        this.updCity = updCity;
    }

    public String getUpdStateProvince() {
        return updStateProvince;
    }

    public void setUpdStateProvince(String updStateProvince) {
        this.updStateProvince = updStateProvince;
    }

    public String getUpdPostalCode() {
        return updPostalCode;
    }

    public void setUpdPostalCode(String updPostalCode) {
        this.updPostalCode = updPostalCode;
    }

    public String getUpdCountry() {
        return updCountry;
    }

    public void setUpdCountry(String updCountry) {
        this.updCountry = updCountry;
    }
}
