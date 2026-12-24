package org.yearup.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "profiles")
public class Profile
{
    @Id
    @Column(name = "user_id")
    private int userId;

    @Column(name = "first_name")
    @NotNull
    @Size(max = 50)
    private String firstName = "";

    @Column(name = "last_name")
    @NotNull
    @Size(max = 50)
    private String lastName = "";

    @Column(name = "phone")
    @NotNull
    @Size(max = 20)
    private String phone = "";

    @Column(name = "email")
    @NotNull
    @Size(max = 200)
    @Email
    private String email = "";

    @Column(name = "address")
    @NotNull
    @Size(max = 200)
    private String address = "";

    @Column(name = "city")
    @NotNull
    @Size(max = 50)
    private String city = "";

    @Column(name = "state")
    @NotNull
    @Size(max = 50)
    private String state = "";

    @Column(name = "zip")
    @NotNull
    @Size(max = 20)
    private String zip = "";

    public Profile()
    {
    }

    public Profile(int userId, String firstName, String lastName, String phone, String email, String address, String city, String state, String zip)
    {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.city = city;
        this.state = state;
        this.zip = zip;
    }

    public int getUserId()
    {
        return userId;
    }

    public void setUserId(int userId)
    {
        this.userId = userId;
    }

    public String getFirstName()
    {
        return firstName;
    }

    public void setFirstName(String firstName)
    {
        this.firstName = firstName;
    }

    public String getLastName()
    {
        return lastName;
    }

    public void setLastName(String lastName)
    {
        this.lastName = lastName;
    }

    public String getPhone()
    {
        return phone;
    }

    public void setPhone(String phone)
    {
        this.phone = phone;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getAddress()
    {
        return address;
    }

    public void setAddress(String address)
    {
        this.address = address;
    }

    public String getCity()
    {
        return city;
    }

    public void setCity(String city)
    {
        this.city = city;
    }

    public String getState()
    {
        return state;
    }

    public void setState(String state)
    {
        this.state = state;
    }

    public String getZip()
    {
        return zip;
    }

    public void setZip(String zip)
    {
        this.zip = zip;
    }
}
