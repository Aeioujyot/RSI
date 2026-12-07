//
//  SplashScreenView.swift
//  EcoTeen
//
//  Created by Abhijyot Chadha on 12/30/24.
//

import SwiftUI



struct SplashScreenView: View {
    @State private var isActive = false
    @State private var size = 0.7
    @State private var opacity = 0.5
    @State private var isSignedUp: Bool = UserDefaults.standard.bool(forKey: "hasSignedUp")

    var body: some View {
        if !isSignedUp && isActive {
            SignUpView(isSignedUp: $isSignedUp)
        }
        else if isActive {
            ContentView()
        }
        else {
            VStack {
                VStack {
                    Image("NoBackgroundEcoTeen")
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(width: 300, height: 400, alignment: .topLeading)
                }
                .scaleEffect(size)
                .opacity(opacity)
                .onAppear {
                    withAnimation(.easeIn(duration: 1.2)) {
                        self.size = 0.9
                        self.opacity = 1.0
                    }
                    DispatchQueue.main.asyncAfter(deadline: .now() + 2) {
                        withAnimation(.easeOut(duration: 1.2)) {
                            self.size = 0.7
                            self.opacity = 0
                        }
                    }
                }
            }
            .onAppear {
                DispatchQueue.main.asyncAfter(deadline: .now()+3.0) {
                    withAnimation(.easeIn(duration: 2)) {
                        self.isActive = true
                    }
                }
            }
        }
    }
}

#Preview {
    SplashScreenView()
}
