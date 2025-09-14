package com.user.dto;

public class UserDto {

	private String phone;
	private String designation;

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public UserDto(String username, String phone, String designation) {
		super();
		this.phone = phone;
		this.designation = designation;
	}

	public UserDto() {
		super();
	}

}
