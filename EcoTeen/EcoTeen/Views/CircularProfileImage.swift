//
//  CircularProfileImage.swift
//  EcoTeen
//
//  Created by Abhijyot Chadha on 3/3/25.
//

import SwiftUI

struct CircularProfileImage: View {
    var size: CGFloat = 60

    var profileImage: UIImage? {
        if let data = UserDefaults.standard.data(forKey: "profileImage"),
           let image = UIImage(data: data) {
            return image
        }
        return nil
    }

    var body: some View {
        Group {
            if let image = profileImage {
                Image(uiImage: image)
                    .resizable()
                    .scaledToFill()
            } else {
                Circle()
                    .fill(Color.gray.opacity(0.3))
                    .overlay(
                        Image(systemName: "person.fill")
                            .foregroundColor(.white)
                    )
            }
        }
        .frame(width: size, height: size)
        .clipShape(Circle())
        .onAppear {
            var profileImage: UIImage? {
                if let data = UserDefaults.standard.data(forKey: "profileImage"),
                   let image = UIImage(data: data) {
                    return image
                }
                return nil
            }
        }
    }
}
