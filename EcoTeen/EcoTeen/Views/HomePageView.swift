//
//  HomePageView.swift
//  EcoTeen
//
//  Created by Abhijyot Chadha on 12/30/24.
//

import SwiftUI

struct HomePageView: View {
    @Environment(FootprintTracker.self) var footprints

    @State var mostRecentFootprint: Double = 0.0

    var userName: String {
        UserDefaults.standard.string(forKey: "userName") ?? "User"
    }

    let items = [
        "Set up a small compost jar for food scraps",
        "Use a reusable lunchbox and water bottle",
        "Help plant flowers or trees at school",
        "Try one vegetarian meal this week",
        "Turn off your gaming console when not in use",
        "Carry a reusable straw for drinks",
        "Recycle old school papers and notebooks",
        "Take shorter showers to save water",
        "Ride your bike or skateboard instead of getting a ride",
        "Support local farmers by buying fruits at a market",
        "Encourage your school to switch to energy-efficient lighting",
        "Say no to plastic straws and use reusable ones",
        "Grow a small potted plant in your room",
        "Donate clothes you’ve outgrown to a charity",
        "Use natural, DIY cleaning products for chores",
        "Wear a sweater instead of turning up the heat",
        "Unplug chargers when not in use",
        "Organize a trash clean-up with friends",
        "Opt for digital homework submissions when allowed",
        "Buy eco-friendly school supplies",
        "Learn how to properly sort recycling items",
        "Collect rainwater for watering plants",
        "Take the bus instead of asking for a car ride",
        "Shop for second-hand or thrifted clothes",
        "Start a small compost for yard or garden waste",
        "Avoid taking unnecessary car trips",
        "Make your own reusable notebook covers",
        "Volunteer at a local environmental club or group",
        "Pick snacks with minimal packaging",
        "Use rechargeable batteries for gadgets",
        "Switch to eco-friendly skincare products",
        "Learn about the local wildlife in your area",
        "Use a cloth towel instead of paper towels",
        "Report leaks or dripping taps to an adult",
        "Try to upcycle old items into something useful",
        "Carpool with friends to school or events",
        "Plant flowers that attract bees or butterflies",
        "Try a dairy-free milk alternative like oat or almond",
        "Choose natural fabrics for your clothing",
        "Plan your lunches to reduce food waste",
        "Create your own DIY solar-powered project",
        "Join or organize a tree-planting event",
        "Ask for a programmable thermostat at home",
        "Reuse jars as pencil holders or planters",
        "Experiment with composting methods",
        "Bring your own reusable produce bags to the store",
        "Support clean energy initiatives at school",
        "Learn basic sewing to repair your clothes",
        "Raise funds for an environmental charity",
        "Wrap gifts in old newspapers or cloth",
        "Recycle old gadgets and electronics",
        "Create eco-friendly New Year’s goals with your friends"
    ]

    private func getCurrentDayIndex() -> Int {
        let calendar = Calendar.current
        let today = Date()
        let startOfYear = calendar.date(from: DateComponents(year: calendar.component(.year, from: today), month: 1, day: 1)) ?? today
        let daysSinceStartOfYear = calendar.dateComponents([.day], from: startOfYear, to: today).day ?? 0

        let weekNumber = daysSinceStartOfYear / 7
        var index = weekNumber
        while index >= items.count {
            index = index - items.count
        }
        return index
    }
    var body: some View {
        ZStack {
            Text("")
                .frame(minWidth: 100, maxWidth: .infinity, minHeight: 100, maxHeight: .infinity)
                .background {
                    Color.green.opacity(0.3)
                        .ignoresSafeArea()
                }

            ScrollView {

                Rectangle()
                    .background(.green.opacity(0.6))
                    .foregroundColor(.green.opacity(0))
                    .cornerRadius(8)
                    .frame(minWidth: 330, maxWidth: 330, minHeight: 200, maxHeight: 200)
                    .position(x: 200, y: 130)
                Text("Your Carbon Footprint:")
                    .font(.custom("Funnel Display", size: 27))
                    .bold()
                    .position(x: 200, y: -150)

                Text(String(footprints.lastFootprint() ?? 0.0))
                    .font(.custom("Funnel Display", size: 75))
                    .bold()
                    .position(x: 200, y: -130)
                Text("2")
                    .font(.custom("Funnel Display", size: 10))
                    .bold()
                    .position(x: 202, y: -141)
                Text("Kg of CO  Per Day")
                    .font(.custom("Funnel Display", size: 20))
                    .bold()
                    .position(x: 200, y: -170)


                Rectangle()
                    .background(.green.opacity(0.6))
                    .foregroundColor(.green.opacity(0))
                    .cornerRadius(8)
                    .frame(minWidth: 330, maxWidth: 330, minHeight: 70, maxHeight: 70)
                    .position(x: 200, y: -105)

                Text(mostRecentFootprint <= 18 ?
                     "You are saving \((18 - mostRecentFootprint), specifier: "%.2f") kg CO₂ per day! \n                 Way to go, EcoTeen!" :
                     "You are using \(mostRecentFootprint - 18, specifier: "%.2f") kg CO₂ more \n than the average teen")
                    .font(.custom("Funnel Display", size: 16))
                    .bold()
                    .position(x: 195, y: -185)



                Rectangle()
                    .background(.green.opacity(0.6))
                    .foregroundColor(.green.opacity(0))
                    .cornerRadius(8)
                    .frame(minWidth: 330, maxWidth: 330, minHeight: 200, maxHeight: 200)
                    .position(x: 200, y: -50)

                Text("AI Suggestion Of The Week")
                    .font(.custom("Funnel Display", size: 22))
                    .bold()
                    .position(x: 200, y: -330)


                Text("\(items[getCurrentDayIndex()])")
                    .font(.custom("Funnel Display", size: 17))
                    .bold()
                    .position(x: 200, y: -315)
                    .lineLimit(3)
                    .multilineTextAlignment(.leading)
                    .padding(.trailing, 90)
                    .padding(.leading, 5)

                Rectangle()
                    .background(.green.opacity(0.6))
                    .foregroundColor(.green.opacity(0))
                    .cornerRadius(8)
                    .frame(minWidth: 330, maxWidth: 330, minHeight: 185, maxHeight: 185)
                    .position(x: 200, y: -100)

                Text("Your Impact")
                    .font(.custom("Funnel Display", size: 27))
                    .bold()
                    .underline()
                    .position(x: 200, y: -365)

                Text("You are using ")
                    .font(.custom("Funnel Display", size: 20))
                    .bold()
                    .position(x: 202, y: -375)
                Text("\((mostRecentFootprint)*0.365)")
                    .font(.custom("Funnel Display", size: 28))
                    .bold()
                    .position(x: 202, y: -375)
                Text(mostRecentFootprint <= 35 ?
                     "metric tones CO₂ per year!" :
                     "metric tones CO₂ more \n than the average teen")
                    .font(.custom("Funnel Display", size: 16))
                    .bold()
                    .position(x: 202, y: -375)








            }
            .padding(.top, 100)

            Rectangle()
                .background(.green.opacity(0.3))
                .foregroundColor(.green.opacity(0))
                .frame(minWidth: 450, maxWidth: 450, minHeight: 200, maxHeight: 200)
                .position(x: 200, y: 0)
            Text("Welcome,             \n      \(userName)!")
                .font(.custom("Funnel Display", size: 31))
                .bold()
                .position(x: 170, y: 35)
            CircularProfileImage(size: 70)
                .position(x: 330, y: 35)
        }
        .onAppear {
            mostRecentFootprint = (footprints.lastFootprint() ?? 0.0)
        }
    }
}

#Preview {
    HomePageView()
}
