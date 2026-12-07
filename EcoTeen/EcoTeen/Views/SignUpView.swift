//
//  SignUpView.swift
//  EcoTeen
//
//  Created by Abhijyot Chadha on 2/25/25.
//

import SwiftUI
import Swift


struct SignUpView: View {
    @Binding var isSignedUp: Bool

    @State private var firstName = ""
    @State private var lastName = ""
    @State private var email = ""
    @State private var password = ""

    @State private var school = ""
    @State private var selectedGrade: String = "<Select Your Grade>"
    @State private var selectedState: String = "<Select Your State>"

    let gradeLevels = ["6th Grade", "7th Grade", "8th Grade", "Freshman", "Sophomore", "Junior", "Senior", "Other"]
    let states = [
        "Alabama", "Alaska", "Arizona", "Arkansas", "California", "Colorado",
        "Connecticut", "Delaware", "Florida", "Georgia", "Hawaii", "Idaho",
        "Illinois", "Indiana", "Iowa", "Kansas", "Kentucky", "Louisiana",
        "Maine", "Maryland", "Massachusetts", "Michigan", "Minnesota",
        "Mississippi", "Missouri", "Montana", "Nebraska", "Nevada",
        "New Hampshire", "New Jersey", "New Mexico", "New York",
        "North Carolina", "North Dakota", "Ohio", "Oklahoma", "Oregon",
        "Pennsylvania", "Rhode Island", "South Carolina", "South Dakota",
        "Tennessee", "Texas", "Utah", "Vermont", "Virginia", "Washington",
        "West Virginia", "Wisconsin", "Wyoming", "Other"
    ]

    var body: some View {
        NavigationView {
            ScrollView {
                VStack(spacing: 20) {
                    Text("Lets Save The Planet!")
                        .font(.largeTitle)
                        .fontWeight(.bold)
                        .foregroundColor(.green)
                        .padding(.bottom, 30)

                    TextField("First Name", text: $firstName)
                        .padding()
                        .background(Color.white)
                        .cornerRadius(8)
                        .shadow(radius: 3)
                        .padding(.horizontal)
                    TextField("Last Name", text: $lastName)
                        .padding()
                        .background(Color.white)
                        .cornerRadius(8)
                        .shadow(radius: 3)
                        .padding(.horizontal)

                    TextField("Email", text: $email)
                        .keyboardType(.emailAddress)
                        .padding()
                        .background(Color.white)
                        .cornerRadius(8)
                        .shadow(radius: 3)
                        .padding(.horizontal)

                    SecureField("Password", text: $password)
                        .padding()
                        .background(Color.white)
                        .cornerRadius(8)
                        .shadow(radius: 3)
                        .padding(.horizontal)

                    VStack(alignment: .leading, spacing: 10) {
                        Text("Education Info")
                            .font(.headline)
                            .foregroundColor(.green)
                            .padding(.horizontal)

                        Picker("Grade Level", selection: $selectedGrade) {
                            ForEach(gradeLevels, id: \.self) { grade in
                                Text(grade)
                            }
                        }
                        .pickerStyle(MenuPickerStyle())
                        .padding(.horizontal)

                        TextField("School", text: $school)
                            .padding()
                            .background(Color.white)
                            .cornerRadius(8)
                            .shadow(radius: 3)
                            .padding(.horizontal)

                        Picker("State", selection: $selectedState) {
                            ForEach(states, id: \.self) { state in
                                Text(state)
                            }
                        }
                        .pickerStyle(MenuPickerStyle())
                        .padding(.horizontal)
                    }

                    Button(action: signUp) {
                        Text("Lets Save Our Planet!")
                            .foregroundColor(.white)
                            .padding()
                            .frame(maxWidth: .infinity)
                            .background(Color.green)
                            .cornerRadius(8)
                    }
                    .padding(.horizontal)
                }
                .padding()
            }
            .background(
                LinearGradient(
                    gradient: Gradient(colors: [Color.green.opacity(0.3), Color.white]),
                    startPoint: .top,
                    endPoint: .bottom
                )
                .edgesIgnoringSafeArea(.all)
            )
            .navigationBarHidden(true)
        }
    }

    func signUp() {
        let defaults = UserDefaults.standard
        defaults.set(true, forKey: "hasSignedUp")
        defaults.set(firstName, forKey: "userName")
        defaults.set(lastName, forKey: "userLastName")
        defaults.set(email, forKey: "userEmail")
        defaults.set(password, forKey: "userPassword")
        defaults.set(selectedGrade, forKey: "userGrade")
        defaults.set(school, forKey: "userSchool")
        defaults.set(selectedState, forKey: "userState")

        isSignedUp = true
    }
}
