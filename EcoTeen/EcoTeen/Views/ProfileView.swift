//
//  ProfileView.swift
//  EcoTeen
//
//  Created by Abhijyot Chadha on 3/3/25.
//

import SwiftUI

struct ImagePicker: UIViewControllerRepresentable {
    @Binding var image: UIImage?
    @Environment(\.presentationMode) var presentationMode

    func makeUIViewController(context: Context) -> UIImagePickerController {
         let picker = UIImagePickerController()
         picker.delegate = context.coordinator
         return picker
    }

    func updateUIViewController(_ uiViewController: UIImagePickerController, context: Context) {
    }

    func makeCoordinator() -> Coordinator {
         Coordinator(self)
    }

    class Coordinator: NSObject, UIImagePickerControllerDelegate, UINavigationControllerDelegate {
         let parent: ImagePicker

         init(_ parent: ImagePicker) {
             self.parent = parent
         }

         func imagePickerController(_ picker: UIImagePickerController, didFinishPickingMediaWithInfo info: [UIImagePickerController.InfoKey : Any]) {
             if let uiImage = info[.originalImage] as? UIImage {
                 parent.image = uiImage
                 if let data = uiImage.jpegData(compressionQuality: 0.8) {
                     UserDefaults.standard.set(data, forKey: "profileImage")
                 }
             }
             parent.presentationMode.wrappedValue.dismiss()
         }

         func imagePickerControllerDidCancel(_ picker: UIImagePickerController) {
             parent.presentationMode.wrappedValue.dismiss()
         }
    }
}

struct ProfileView: View {
    @State private var profileImage: UIImage? = nil
    @State private var showImagePicker = false
    @State private var showSaveAlert = false

    @State private var firstName: String = ""
    @State private var lastName: String = ""
    @State private var email: String = ""
    @State private var grade: String = ""
    @State private var school: String = ""
    @State private var stateValue: String = ""

    func loadUserDetails() {
        let defaults = UserDefaults.standard
        firstName = defaults.string(forKey: "userName") ?? ""
        lastName = defaults.string(forKey: "userLastName") ?? ""
        email = defaults.string(forKey: "userEmail") ?? ""
        grade = defaults.string(forKey: "userGrade") ?? ""
        school = defaults.string(forKey: "userSchool") ?? ""
        stateValue = defaults.string(forKey: "userState") ?? ""
    }

    func saveUserDetails() {
        let defaults = UserDefaults.standard
        defaults.set(firstName, forKey: "userName")
        defaults.set(lastName, forKey: "userLastName")
        defaults.set(email, forKey: "userEmail")
        defaults.set(grade, forKey: "userGrade")
        defaults.set(school, forKey: "userSchool")
        defaults.set(stateValue, forKey: "userState")
    }

    func loadProfileImage() {
        if let data = UserDefaults.standard.data(forKey: "profileImage"),
           let uiImage = UIImage(data: data) {
            self.profileImage = uiImage
        }
    }

    var body: some View {
        NavigationView {
            ScrollView {
                VStack(spacing: 30) {
                    ZStack {
                        if let image = profileImage {
                            Image(uiImage: image)
                                .resizable()
                                .scaledToFill()
                                .frame(width: 120, height: 120)
                                .clipShape(Circle())
                                .overlay(Circle().stroke(Color.green, lineWidth: 4))
                                .shadow(radius: 7)
                        } else {
                            Circle()
                                .fill(Color.green)
                                .frame(width: 120, height: 120)
                                .overlay(
                                    Text("Select Photo")
                                        .foregroundColor(.white)
                                        .font(.caption)
                                )
                        }
                    }
                    .onTapGesture {
                        self.showImagePicker = true
                    }

                    VStack(alignment: .leading, spacing: 15) {
                        Group {
                            Text("**Note: You may need to refresh to see changes after saving")
                                .font(.system(size: 10))
                                .foregroundColor(.gray)
                            Text("First Name:")
                                .fontWeight(.semibold)
                            TextField("Enter first name", text: $firstName)
                                .textFieldStyle(RoundedBorderTextFieldStyle())

                            Text("Last Name:")
                                .fontWeight(.semibold)
                            TextField("Enter last name", text: $lastName)
                                .textFieldStyle(RoundedBorderTextFieldStyle())

                            Text("Email:")
                                .fontWeight(.semibold)
                            TextField("Enter email", text: $email)
                                .textFieldStyle(RoundedBorderTextFieldStyle())
                                .keyboardType(.emailAddress)

                            Text("Grade:")
                                .fontWeight(.semibold)
                            TextField("Enter grade", text: $grade)
                                .textFieldStyle(RoundedBorderTextFieldStyle())

                            Text("School:")
                                .fontWeight(.semibold)
                            TextField("Enter school", text: $school)
                                .textFieldStyle(RoundedBorderTextFieldStyle())

                            Text("State:")
                                .fontWeight(.semibold)
                            TextField("Enter state", text: $stateValue)
                                .textFieldStyle(RoundedBorderTextFieldStyle())
                        }
                    }
                    .padding()
                    .background(Color.green.opacity(0.25))
                    .cornerRadius(10)

                    Button(action: {
                        saveUserDetails()
                        showSaveAlert = true
                    }) {
                        Text("Save")
                            .foregroundColor(.white)
                            .padding()
                            .frame(maxWidth: .infinity)
                            .background(Color.green.opacity(0.8))
                            .cornerRadius(10)
                    }
                    .padding(.horizontal)
                    .alert(isPresented: $showSaveAlert) {
                        Alert(title: Text("Success"),
                              message: Text("Your changes have been saved."),
                              dismissButton: .default(Text("OK")))
                    }

                    Spacer()
                }
                .padding()
            }
            .background(Color.green.opacity(0.15).edgesIgnoringSafeArea(.all))
            .navigationTitle("Your EcoTeen Profile")
            .onAppear {
                loadProfileImage()
                loadUserDetails()
            }
            .sheet(isPresented: $showImagePicker) {
                ImagePicker(image: $profileImage)
            }
        }
    }
}

#Preview {
    ProfileView()
}
