package ch.vaudoise.domain.client.model;

import java.time.LocalDate;

public class Client {
    private String id;
    private ClientType type; // "person" ou "company"
    private String name;
    private LocalDate birthdate; // nullable si company
    private String companyIdentifier; // nullable si person
    private String phone;
    private String email;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ClientType getType() {
        return type;
    }

    public void setType(ClientType type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getBirthdate() {
        return birthdate;
    }

    public void setBirthdate(LocalDate birthdate) {
        this.birthdate = birthdate;
    }

    public String getCompanyIdentifier() {
        return companyIdentifier;
    }

    public void setCompanyIdentifier(String companyIdentifier) {
        this.companyIdentifier = companyIdentifier;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean estValide() {
        return estNomEmailTelephoneValide()
                && (type == ClientType.COMPANY || estDateValide(birthdate))
                && (type == ClientType.PERSON || companyIdentifier != null && !companyIdentifier.isEmpty());
    }

    public boolean estNomEmailTelephoneValide() {
        return estNomValide(name) && estEmailValide(email) && estTelephoneValide(phone);
    }

    private boolean estNomValide(String name) {
        return name != null && !name.trim().isEmpty();
    }

    private boolean estEmailValide(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private boolean estTelephoneValide(String telephone) {
        return telephone != null && telephone.matches("^\\+?[0-9]{10,15}$");
    }

    private boolean estDateValide(LocalDate date) {
        return date != null && !date.isAfter(LocalDate.now());
    }

}