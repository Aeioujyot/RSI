//
//  ContentView.swift
//  EcoTeen
//
//  Created by Abhijyot Chadha on 12/29/24.
//

import SwiftUI
import UserNotifications


func scheduleDailyNotificationsIfNeeded() {
    let center = UNUserNotificationCenter.current()

    center.getPendingNotificationRequests { requests in
        let hasMorningNotification = requests.contains { $0.identifier == "dailyEcoTeenNotificationAM" }
        let hasEveningNotification = requests.contains { $0.identifier == "dailyEcoTeenNotificationPM" }

        if !hasMorningNotification || !hasEveningNotification {
            center.requestAuthorization(options: [.alert, .sound]) { granted, error in
                if granted && error == nil {
                    if !hasMorningNotification {
                        let morningContent = UNMutableNotificationContent()
                        morningContent.title = "Rise and Shine, EcoTeen!"
                        morningContent.body = "Kickstart your day by tracking your carbon footprint. Every eco step counts toward a greener future!"
                        morningContent.sound = UNNotificationSound.default

                        var morningComponents = DateComponents()
                        morningComponents.hour = 8
                        morningComponents.minute = 0
                        let morningTrigger = UNCalendarNotificationTrigger(dateMatching: morningComponents, repeats: true)

                        let morningRequest = UNNotificationRequest(identifier: "dailyEcoTeenNotificationAM", content: morningContent, trigger: morningTrigger)

                        center.add(morningRequest) { error in
                            if let error = error {
                                print("Error scheduling morning notification: \(error.localizedDescription)")
                            }
                        }
                    }

                    if !hasEveningNotification {
                        let eveningContent = UNMutableNotificationContent()
                        eveningContent.title = "Good Evening, EcoTeen!"
                        eveningContent.body = "Unleash your inner eco-warrior tonight! Log your carbon footprint and power up our green revolution for a brighter future!"
                        eveningContent.sound = UNNotificationSound.default

                        var eveningComponents = DateComponents()
                        eveningComponents.hour = 18
                        eveningComponents.minute = 0
                        let eveningTrigger = UNCalendarNotificationTrigger(dateMatching: eveningComponents, repeats: true)

                        let eveningRequest = UNNotificationRequest(identifier: "dailyEcoTeenNotificationPM", content: eveningContent, trigger: eveningTrigger)

                        center.add(eveningRequest) { error in
                            if let error = error {
                                print("Error scheduling evening notification: \(error.localizedDescription)")
                            }
                        }
                    }
                } else {
                    print("Notification permission denied or an error occurred: \(String(describing: error))")
                }
            }
        }
    }
}


struct ContentView: View {

    init() {
        scheduleDailyNotificationsIfNeeded()
    }

    @State var footprints = FootprintTracker()
    var body: some View {
        TabView {
            HomePageView()
                .preferredColorScheme(.light)
                .tabItem {
                    Image(systemName: "house")
                    Text("Home")
                }

            CarbonCalcView()
                .preferredColorScheme(.light)
                .tabItem {
                    Image(systemName: "plus.forwardslash.minus")
                    Text("CarbonCalc")
                }

            CarbonHistoryView()
                .preferredColorScheme(.light)
                .tabItem {
                    Image(systemName: "globe.americas.fill")
                    Text("History")
                }
            QotdView()
                .preferredColorScheme(.light)
                .tabItem {
                    Image(systemName: "gamecontroller.fill")
                    Text("QOTD")
                }
            ProfileView()
                .preferredColorScheme(.light)
                .tabItem {
                    Image(systemName: "person.crop.circle")
                    Text("Profile")
                }
        }
        .environment(footprints)
    }
}

#Preview {
    ContentView()
}
