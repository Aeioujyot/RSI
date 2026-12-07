//
//  QotdView.swift
//  EcoTeen
//
//  Created by Abhijyot Chadha on 2/15/25.
//

import SwiftUI

struct QotdView: View {

    let allQuestions: [(question: String, answer: Bool)] = [
        ("The Amazon Rainforest produces about 20% of the world’s oxygen.", true),
        ("Plastic can take over 1,000 years to decompose in landfills.", true),
        ("Deforestation has no impact on climate change.", false),
        ("Recycling one aluminum can saves enough energy to power a TV for three hours.", true),
        ("The ozone layer is responsible for trapping greenhouse gases on Earth.", false),
        ("Water pollution only affects marine animals and has no impact on human health.", false),
        ("Solar energy is a non-renewable resource.", false),
        ("Coral reefs are dying due to ocean acidification and rising sea temperatures.", true),
        ("Earth has lost nearly half of its forests in the last century due to deforestation.", true),
        ("Turning off unused electronics does not significantly save energy.", false),
        ("Burning fossil fuels releases carbon dioxide, which contributes to global warming.", true),
        ("Overfishing has no significant impact on marine ecosystems.", false),
        ("Air pollution can lead to respiratory diseases in humans.", true),
        ("Renewable energy sources like wind and solar power are unlimited.", true),
        ("The Great Pacific Garbage Patch is mostly made up of plastic waste.", true),
        ("Climate change has no effect on weather patterns.", false),
        ("Methane is a more potent greenhouse gas than carbon dioxide.", true),
        ("Using public transportation can help reduce carbon emissions.", true),
        ("Planting more trees can help combat climate change.", true),
        ("LED light bulbs use more energy than incandescent bulbs.", false),
        ("Deforestation contributes to soil erosion and loss of biodiversity.", true),
        ("Electric cars produce more CO2 emissions than gasoline cars over their lifetime.", false),
        ("Oceans absorb about 30% of human-generated CO2 emissions.", true),
        ("Single-use plastics are easily biodegradable.", false),
        ("Fracking for oil and gas has no environmental risks.", false),
        ("Extreme weather events are becoming more frequent due to climate change.", true),
        ("Microplastics have been found in drinking water and even human bodies.", true),
        ("Bees and other pollinators play a crucial role in global food production.", true),
        ("Nuclear power plants emit high amounts of CO2.", false),
        ("Using a reusable water bottle reduces plastic waste significantly.", true),
        ("Coral bleaching is caused by increasing ocean temperatures.", true),
        ("Fast fashion has little environmental impact.", false),
        ("Wetlands help purify water and prevent flooding.", true),
        ("Renewable energy sources will never be able to fully replace fossil fuels.", false),
        ("Shutting down coal power plants reduces air pollution.", true),
        ("Meat production is a major contributor to greenhouse gas emissions.", true),
        ("Acid rain is caused by industrial pollution and burning fossil fuels.", true),
        ("Switching to plant-based diets can lower one’s carbon footprint.", true),
        ("Composting helps reduce methane emissions from landfills.", true),
        ("Wind turbines are harmful to bird populations.", false),
        ("Electric cars help reduce air pollution in cities.", true),
        ("Genetically modified organisms (GMOs) can help improve crop resilience.", true),
        ("Fracking produces large amounts of wastewater, which can contaminate drinking water.", true),
        ("Hydropower is a completely clean energy source with no environmental impact.", false),
        ("The deforestation of the Amazon has been linked to illegal logging and cattle ranching.", true),
        ("Overuse of fertilizers can lead to nutrient pollution in waterways.", true),
        ("Electric vehicles contribute to global warming because of their battery production.", true),
        ("The fashion industry is responsible for more carbon emissions than international flights and shipping combined.", true),
        ("More than 90% of plastic waste in the ocean comes from just 10 rivers.", true),
        ("Fish populations are increasing globally due to sustainable fishing practices.", false),
        ("A plant-based diet can help preserve water resources.", true),
        ("The Arctic is warming twice as fast as the global average due to climate change.", true),
        ("Bamboo is a sustainable alternative to wood because it grows quickly and requires little water.", true),
        ("Most plastic pollution in the ocean comes from large shipping containers.", false),
        ("E-waste is one of the fastest-growing waste streams in the world.", true),
        ("Asbestos is a major contributor to air pollution.", false),
        ("Hydrogen fuel cells emit only water vapor and heat, making them a clean energy source.", true),
        ("The increase in global temperatures is not due to human activities.", false),
        ("Pesticides used in farming can harm non-target species like bees.", true),
        ("Bottled water has a lower environmental impact than tap water.", false),
        ("Fossil fuel extraction contributes to habitat destruction and soil degradation.", true),
        ("The world’s coral reefs are projected to be mostly dead by 2050.", true),
        ("Solar panels need sunlight to generate electricity, so they are ineffective in colder climates.", false),
        ("Wind energy can be generated even on cloudy days or during the night.", true),
        ("The transportation sector is the largest contributor to global CO2 emissions.", true),
        ("The amount of water needed to produce beef is higher than that for other animal products.", true),
        ("The use of reusable shopping bags can reduce plastic waste significantly.", true),
        ("Electric vehicles are entirely free from environmental impact.", false),
        ("The majority of global freshwater resources are used for agricultural purposes.", true),
        ("Waste-to-energy plants burn trash to create electricity and reduce landfill waste.", true),
        ("Overconsumption of meat leads to deforestation and land degradation.", true),
        ("Genetic modification of crops can make them more resistant to extreme weather conditions.", true),
        ("Biofuels are always a more sustainable alternative to fossil fuels.", false),
        ("A significant portion of landfills is made up of food waste.", true),
        ("Reforestation is an effective strategy to combat climate change.", true),
        ("Rising sea levels threaten coastal cities and islands around the world.", true),
        ("Urbanization leads to the destruction of natural habitats for wildlife.", true),
        ("The use of non-toxic, biodegradable cleaning products can reduce water pollution.", true),
        ("Human activities have accelerated the extinction rate of species worldwide.", true),
        ("A carbon tax can help reduce carbon emissions by making polluting activities more expensive.", true),
        ("Methane is often released during the extraction of natural gas.", true),
        ("The melting of polar ice caps contributes to rising sea levels.", true),
        ("A plant-based diet is less resource-intensive than a meat-based diet.", true),
        ("Sustainable farming practices reduce the impact of agriculture on the environment.", true),
        ("The loss of biodiversity affects ecosystem services like pollination and water filtration.", true),
        ("Countries that invest in renewable energy create more jobs than those that rely on fossil fuels.", true),
        ("Greenhouse gases like CO2 and methane trap heat in the atmosphere and contribute to global warming.", true),
        ("Recycling helps reduce the demand for raw materials and conserves energy.", true),
        ("Human overpopulation is the root cause of many environmental problems.", true),
        ("The production of plastic products is one of the main causes of global pollution.", true),
        ("Rising CO2 levels are responsible for the acidification of oceans.", true),
        ("Tidal energy harnesses the power of ocean tides to generate electricity.", true),
        ("Most waste plastic can be recycled into new plastic products.", false),
        ("Green roofs can help improve air quality and reduce urban heat islands.", true),
        ("The production of paper contributes significantly to deforestation.", true),
        ("Air quality is not affected by transportation emissions.", false),
        ("Biofuels can be produced from waste materials such as agricultural residue.", true),
        ("Human consumption of natural resources is sustainable and balanced.", false),
        ("Earth's ecosystems can handle any amount of human-made pollution.", false),
        ("Countries with higher rates of deforestation often experience reduced rainfall.", true),
        ("Geothermal energy is only viable in specific regions with high volcanic activity.", true),
        ("The Great Barrier Reef has been heavily damaged due to pollution and climate change.", true),
        ("Coral reefs can recover from bleaching if the temperature returns to normal levels quickly.", true),
        ("Fracking for natural gas has been shown to increase earthquake activity.", true),
        ("Electricity from coal is considered a renewable source of energy.", false),
        ("Large-scale solar farms can displace agricultural land and disrupt local ecosystems.", true),
        ("Small plastic particles, called microplastics, are found in nearly all ecosystems on Earth.", true),
        ("A zero-waste lifestyle means no waste is generated, including food scraps.", false),
        ("Wildfires have been increasing in frequency due to changing climate conditions.", true),
        ("The energy required to produce solar panels outweighs their environmental benefits.", false),
        ("Green energy is more expensive than conventional energy sources.", false),
        ("Ozone depletion contributes to skin cancer and cataracts in humans.", true),
        ("Recycling all types of plastics is currently feasible and effective.", false),
        ("Vegetarianism significantly reduces the environmental impact compared to an omnivorous diet.", true),
        ("Ocean acidification can harm marine life, especially coral reefs and shellfish.", true),
        ("The use of non-toxic, biodegradable cleaning products can reduce water pollution.", true),
        ("Urban sprawl increases the demand for automobiles and reduces public transportation use.", true),
        ("Fossil fuels are the only viable energy sources for large-scale electricity generation.", false),
        ("Climate change is a natural occurrence and is not influenced by human activities.", false),
        ("Switching to plant-based protein sources can lower environmental impacts like water and land use.", true),
        ("The earth’s natural carbon cycle is no longer balanced due to human influence.", true),
        ("Carbon dioxide is a greenhouse gas that traps heat in the atmosphere.", true),
        ("Deforestation increases the amount of oxygen in the atmosphere.", false),
        ("The ozone layer protects Earth from harmful ultraviolet radiation.", true),
        ("Biofuels are always a sustainable alternative to fossil fuels.", false),
        ("A plant-based diet has a lower environmental impact than a meat-based diet.", true),
        ("Plastic bags can take hundreds of years to decompose.", true),
        ("Wind turbines can generate electricity without emitting greenhouse gases.", true),
        ("Bees are essential for pollination and food production.", true),
        ("Renewable energy sources are always more expensive than fossil fuels.", false),
        ("Electric cars produce zero emissions while driving.", true),
        ("Overfishing leads to the depletion of fish populations.", true),
        ("Hydroelectric power plants have no environmental impact.", false),
        ("The Amazon Rainforest is often called the 'lungs of the Earth' because it produces a large portion of oxygen.", true),
        ("The use of single-use plastics is harmful to the environment.", true),
        ("Reducing meat consumption can lower one's carbon footprint.", true),
        ("The energy used to produce a solar panel outweighs its environmental benefits.", false),
        ("Geothermal energy is a renewable resource that relies on the Earth's natural heat.", true),
        ("The average American produces over 4 pounds of waste per day.", true),
        ("Recycling helps to conserve natural resources and reduce landfill waste.", true),
        ("Marine pollution is a major threat to ocean ecosystems.", true),
        ("Renewable energy sources like wind and solar power are finite resources.", false),
        ("Sustainable farming practices can reduce soil degradation and water pollution.", true),
        ("Plastic waste in the ocean poses a threat to marine life.", true),
        ("Forests act as carbon sinks and help reduce the amount of CO2 in the atmosphere.", true),
        ("The fashion industry is one of the largest contributors to water pollution.", true),
        ("Tidal energy is a renewable energy source that harnesses the power of ocean tides.", true),
        ("Burning fossil fuels for energy does not contribute to air pollution.", false),
        ("E-waste recycling helps recover valuable materials and reduce harmful waste.", true),
        ("The transportation sector is a major source of air pollution.", true),
        ("The use of pesticides can harm biodiversity by killing non-target species.", true),
        ("A shift to sustainable farming practices can help mitigate climate change.", true),
        ("Reducing the use of plastic packaging can help decrease plastic pollution.", true),
        ("Solar panels can be installed on rooftops to generate clean electricity.", true),
        ("The production of paper contributes to deforestation.", true),
        ("The Arctic is warming at a rate twice as fast as the global average.", true),
        ("The use of chemical fertilizers in farming contributes to water pollution.", true),
        ("The burning of fossil fuels is the largest source of global air pollution.", true),
        ("Wind farms do not produce noise pollution.", false),
        ("Overfishing is one of the leading causes of marine biodiversity loss.", true),
        ("The use of electric cars is a solution to reducing air pollution.", true),
        ("Air pollution has no significant impact on human health.", false),
        ("Green roofs help to improve air quality and reduce the urban heat island effect.", true),
        ("Increased industrial activity contributes to soil and water pollution.", true),
        ("The fashion industry is the second-largest contributor to global water pollution.", true),
        ("The process of fracking can contaminate groundwater with harmful chemicals.", true),
        ("A carbon tax is a policy designed to reduce carbon emissions.", true),
        ("The use of natural gas is a major contributor to climate change.", false),
        ("Rising sea levels threaten low-lying islands and coastal cities.", true),
        ("Forests are vital for absorbing carbon dioxide and producing oxygen.", true),
        ("Plastic bottles are easily recycled into new products.", false),
        ("The extraction of minerals from the Earth can cause significant environmental damage.", true),
        ("Using public transportation can help reduce the carbon footprint of a city.", true),
        ("Coral reefs are resilient and can recover from bleaching events.", false),
        ("The melting of glaciers and ice caps contributes to rising sea levels.", true),
        ("Most plastic waste in the ocean comes from land-based sources.", true),
        ("Using organic fertilizers is better for the environment than using chemical fertilizers.", true),
        ("Reforestation is an effective way to combat climate change.", true),
        ("Overconsumption of water resources can lead to water scarcity.", true),
        ("Aquaculture is a sustainable practice that does not harm the environment.", false),
        ("Climate change leads to more extreme weather events, such as hurricanes and droughts.", true),
        ("Coal is a clean and renewable energy source.", false),
        ("Human activities, such as deforestation, contribute to global warming.", true),
        ("Electric vehicles are the only solution to reducing carbon emissions from transportation.", false),
        ("Biodiversity loss affects the stability of ecosystems.", true),
        ("Sustainable energy sources like wind and solar power have no environmental impact.", false),
        ("The use of alternative energy sources can reduce dependence on fossil fuels.", true),
        ("Desalination is an energy-intensive process that can have negative environmental impacts.", true),
        ("Electric cars are more expensive to maintain than gasoline cars.", true),
        ("The use of composting can reduce methane emissions from landfills.", true),
        ("The use of pesticides is essential for food production.", false),
        ("Water pollution is a major threat to human health and biodiversity.", true),
        ("The fashion industry contributes to global carbon emissions.", true),
        ("Trees provide shade and help reduce the heat island effect in cities.", true),
        ("A circular economy encourages the reuse and recycling of materials.", true),
        ("Recycling is not effective at reducing waste in landfills.", false),
        ("Many marine animals mistake plastic debris for food and ingest it.", true),
        ("Biofuels produced from food crops can contribute to deforestation.", true),
        ("The use of nuclear power does not produce greenhouse gases.", true),
        ("Greenhouses gases trap heat in the Earth's atmosphere and contribute to global warming.", true),
        ("Rainforests are important for regulating global temperatures and weather patterns.", true),
        ("The fashion industry is a minor contributor to water and air pollution.", false),
        ("The construction of dams for hydropower can have negative environmental impacts.", true),
        ("The production of plastic products requires the use of fossil fuels.", true),
        ("The production of meat and dairy products has a lower environmental impact than plant-based foods.", false),
        ("The use of reusable bags helps reduce plastic waste.", true),
        ("Climate change has little impact on agriculture and food production.", false),
        ("The use of nuclear power is associated with the production of radioactive waste.", true),
        ("Recycling glass helps conserve natural resources and reduce energy consumption.", true),
        ("The extraction of oil from tar sands contributes to deforestation and water pollution.", true),
        ("Burning wood for energy is considered a renewable practice.", true),
        ("The transportation sector is responsible for more than 25% of global greenhouse gas emissions.", true),
        ("Biofuels made from algae do not compete with food production.", true),
        ("One of the largest sources of marine pollution is plastic waste.", true),
        ("Overuse of groundwater resources can lead to the depletion of aquifers.", true),
        ("The fashion industry has no significant environmental impact.", false),
        ("The construction of urban areas leads to the destruction of natural habitats.", true),
        ("Recycling paper reduces the need to cut down trees.", true),
        ("The fashion industry contributes to global water consumption.", true),
        ("Eating locally grown food reduces the environmental impact of food transportation.", true),
        ("Solar energy is a renewable energy source that reduces reliance on fossil fuels.", true),
        ("Greenhouses gases such as methane and carbon dioxide trap heat in the atmosphere.", true),
        ("The use of plastic straws is a major contributor to ocean pollution.", true),
        ("Renewable energy sources are always less efficient than fossil fuels.", false),
        ("Recycling aluminum saves more energy than recycling glass.", true),
        ("Coal mining does not cause habitat destruction.", false),
        ("The fashion industry is responsible for a significant amount of global water pollution.", true),
        ("The extraction of oil is a major contributor to air pollution.", true),
        ("Electric vehicles are powered entirely by renewable energy.", false),
        ("The ozone layer has been largely repaired due to international efforts.", true),
        ("The production of cement is responsible for a significant amount of global CO2 emissions.", true),
        ("The Great Barrier Reef is the largest living structure on Earth.", true),
        ("Biodiversity loss has no impact on human health.", false),
        ("Industrial agriculture contributes significantly to soil degradation.", true),
        ("Pollution from agriculture can lead to algal blooms in oceans and lakes.", true),
        ("The Arctic ice cap is rapidly melting due to global warming.", true),
        ("Desertification is caused by the overuse of land and water resources.", true),
        ("Sustainable forestry practices help reduce deforestation.", true),
        ("Human-caused climate change is affecting animal migration patterns.", true),
        ("The production of synthetic fertilizers contributes to environmental pollution.", true),
        ("The overuse of antibiotics in farming can contribute to antibiotic resistance.", true),
        ("Wind farms can disrupt bird migration patterns.", true),
        ("Human activities are the leading cause of deforestation worldwide.", true),
        ("The consumption of bottled water has a lower environmental impact than tap water.", false),
        ("Natural gas is a clean and renewable energy source.", false),
        ("The expansion of urban areas leads to increased air pollution.", true),
        ("Nuclear power does not contribute to air pollution.", true),
        ("Forests act as carbon sinks by absorbing carbon dioxide from the atmosphere.", true),
        ("The production of synthetic clothing fibers contributes to microplastic pollution.", true),
        ("The destruction of wetlands increases the risk of flooding.", true),
        ("Wastewater treatment plants are crucial for reducing water pollution.", true),
        ("A global shift to renewable energy would eliminate all environmental impacts.", false),
        ("The loss of pollinators, such as bees, could significantly affect food production.", true),
        ("Switching to a plant-based diet is the most effective way to reduce personal environmental impact.", true),
        ("The recycling of plastic is a highly effective process for reducing waste.", false),
        ("Overfishing has a devastating impact on marine ecosystems.", true),
        ("Hydropower is a completely sustainable form of energy.", false),
        ("Reducing meat consumption is one of the most effective ways to conserve water resources.", true),
        ("Water scarcity is a growing global issue due to overuse and climate change.", true),
        ("The Arctic is home to a wide variety of species that are threatened by climate change.", true),
        ("Reducing food waste can help decrease the environmental impact of agriculture.", true),
        ("Using energy-efficient appliances helps reduce electricity consumption.", true),
        ("The use of plastic bags is a major contributor to global plastic pollution.", true),
        ("Increasing urbanization leads to the destruction of wetlands and forests.", true),
        ("Tidal energy is a form of renewable energy that harnesses the power of ocean tides.", true),
        ("Soil erosion can be caused by deforestation and poor land management practices.", true),
        ("Humans are the primary cause of the extinction of many species worldwide.", true),
        ("The energy used to produce steel can be reduced by recycling scrap metal.", true),
        ("Sustainable fishing practices can help prevent overfishing.", true),
        ("Wildlife corridors help connect fragmented habitats for animals.", true),
        ("Plastic bags are banned in many countries to reduce pollution.", true),
        ("The use of genetically modified crops can help address food security issues.", true),
        ("The majority of the Earth's water is locked in glaciers and ice caps.", true),
        ("Watering plants with rainwater is more sustainable than using tap water.", true),
        ("Most electronic waste is disposed of in landfills rather than recycled.", true),
        ("Trees in urban areas can help lower air pollution levels.", true),
        ("Organic farming relies heavily on synthetic pesticides and fertilizers.", false),
        ("Electric cars contribute to less noise pollution compared to gasoline vehicles.", true),
        ("A large portion of global biodiversity is found in tropical rainforests.", true),
        ("Wind energy is one of the most reliable renewable energy sources.", false),
        ("The largest contributor to deforestation worldwide is agricultural expansion.", true),
        ("The energy efficiency of LED light bulbs can be over 90%.", true),
        ("The Arctic ice sheet is shrinking at an accelerated rate due to climate change.", true),
        ("Sea level rise threatens both coastal ecosystems and human infrastructure.", true),
        ("Algae blooms in water bodies are caused by excess nutrients and can harm aquatic life.", true),
        ("Environmental education is key to raising awareness and promoting conservation.", true),
        ("Using native plants in landscaping helps conserve water and support local wildlife.", true),
        ("Air conditioners contribute to global warming by releasing greenhouse gases.", true),
        ("Coconut oil is a sustainable alternative to palm oil in many products.", true),
        ("Bananas are grown in tropical countries and are highly susceptible to climate change.", true),
        ("The fashion industry is a leading cause of microplastic pollution in oceans.", true),
        ("Agricultural runoff can contribute to nutrient pollution in lakes and rivers.", true),
        ("Rivers can be used to generate renewable energy through hydroelectric dams.", true),
        ("The protection of wetlands is essential for maintaining biodiversity.", true),
        ("Plastic straws are often unnecessary and can be replaced with reusable alternatives.", true),
        ("Solar power can be harnessed even in cloudy regions with the use of photovoltaic panels.", true),
        ("Carpooling helps reduce the number of vehicles on the road, thus reducing emissions.", true),
        ("The construction of new highways often leads to habitat fragmentation.", true),
        ("Soil erosion can be mitigated by planting cover crops or using terracing techniques.", true),
        ("The demand for palm oil has led to widespread deforestation in Southeast Asia.", true),
        ("Bees are crucial for the pollination of many crops that humans rely on for food.", true),
        ("The extraction of rare minerals for technology can have significant environmental impacts.", true),
        ("The use of paper products made from recycled paper helps save trees.", true),
        ("The burning of coal contributes significantly to air pollution and climate change.", true),
        ("The adoption of electric buses can significantly reduce urban air pollution.", true),
        ("The decline of bee populations is a major threat to global food production.", true),
        ("Artificial fertilizers can cause soil degradation and harm aquatic ecosystems.", true),
        ("Human activities have contributed to the extinction of many species worldwide.", true),
        ("Geothermal energy can be harnessed from the Earth’s internal heat.", true),
        ("Many species of birds migrate long distances to find suitable habitats.", true),
        ("Tidal energy is a renewable energy source generated by the movement of ocean tides.", true),
        ("The burning of fossil fuels in transportation is one of the largest sources of CO2 emissions.", true),
        ("Agricultural practices that promote soil health help increase crop yields in the long run.", true),
        ("Forests play a vital role in regulating the Earth's climate by storing carbon.", true),
        ("E-waste recycling helps recover valuable metals such as gold and copper.", true),
        ("Urban agriculture can help reduce the carbon footprint of food production.", true),
        ("Overgrazing by livestock can lead to desertification in some regions.", true),
        ("The production of biofuels from algae is an emerging and sustainable energy source.", true),
        ("Global warming is expected to increase the frequency of extreme weather events.", true),
        ("Waste-to-energy plants convert waste materials into usable energy.", true),
        ("Sharks play an important role in maintaining the balance of marine ecosystems.", true),
        ("Replanting forests after deforestation can help restore ecosystems and absorb carbon.", true),
        ("The use of biodegradable plastics is a solution to reduce plastic pollution.", true),
        ("Public transportation can significantly reduce greenhouse gas emissions in cities.", true),
        ("The global demand for beef is a major driver of deforestation in the Amazon.", true),
        ("Hydropower is one of the oldest forms of renewable energy.", true),
        ("Wind turbines can be built on land or offshore, where winds are strongest.", true),
        ("The consumption of local and seasonal food helps reduce carbon emissions from transportation.", true),
        ("Natural disasters like hurricanes and wildfires are becoming more intense due to climate change.", true),
        ("The pollution of the Great Barrier Reef is harming marine life and coral ecosystems.", true),
        ("The fashion industry is one of the largest water consumers in the world.", true),
        ("Natural fertilizers like compost enrich soil health without harming the environment.", true),
        ("The Great Wall of China is visible from space, but it is not a natural wonder.", false),
        ("Climate change can cause the migration of species to new areas, disrupting ecosystems.", true),
        ("Recycling paper reduces the need for deforestation and conserves natural resources.", true),
        ("Carbon capture technology is being developed to capture and store carbon dioxide emissions.", true),
        ("The population growth in coastal cities is exacerbating the risks of sea-level rise.", true),
        ("The extraction of sand for construction is a growing environmental concern.", true),
        ("Rainforests are vital for maintaining the Earth’s biodiversity and regulating the climate.", true),
        ("Electric cars are more environmentally friendly than traditional gasoline vehicles.", true),
        ("The fashion industry uses more water than the oil industry worldwide.", true),
        ("Growing your own food can reduce your environmental impact by cutting down on food transportation.", true),
        ("Endangered species are at risk due to habitat destruction and climate change.", true),
        ("Green spaces in urban areas help promote physical and mental well-being.", true),
        ("The production of single-use plastic products contributes significantly to global pollution.", true),
        ("Offshore wind farms are becoming a major renewable energy source in some regions.", true),
        ("Plastic waste is harmful to marine life and can enter the food chain.", true),
        ("Increasing energy efficiency in buildings helps reduce the overall carbon footprint.", true),
        ("The construction of dams can disrupt local ecosystems and wildlife migration.", true),
        ("The transition to renewable energy sources is key to mitigating climate change.", true),
        ("The introduction of invasive species can harm local ecosystems and biodiversity.", true),
        ("Organic waste such as food scraps can be composted instead of sent to landfills.", true),
        ("Public awareness campaigns can help reduce the use of disposable plastics.", true),
        ("The amount of water required to produce cotton is unsustainable in some regions.", true),
        ("Green roofs can reduce energy consumption in buildings by insulating against temperature extremes.", true),
        ("The use of solar panels can significantly reduce the electricity costs of a home.", true),
        ("Coastal ecosystems like mangroves help protect against storm surges and rising sea levels.", true),
        ("Reducing the consumption of fast fashion can help reduce pollution and conserve resources.", true),
        ("The destruction of coral reefs poses a major threat to marine biodiversity.", true),
        ("Building sustainable cities is a key solution to reducing urban environmental impacts.", true),
        ("A circular economy encourages reusing materials and reducing waste generation.", true),
        ("The extraction of water for agriculture can lead to the depletion of groundwater resources.", true),
        ("The rise in global temperatures is causing the polar ice caps to melt at an alarming rate.", true),
        ("Green energy solutions can drive job growth in developing countries.", true),
        ("Implementing energy-efficient technologies in industries can lead to major reductions in emissions.", true),
    ]

    @State private var correctAnswerGiven: Bool? = nil
    @State private var showFeedback: Bool = false
    @State private var feedbackMessage: String = ""

    private func getCurrentDayIndex() -> Int {
        let calendar = Calendar.current
        let today = Date()
        let startOfYear = calendar.date(from: DateComponents(year: calendar.component(.year, from: today), month: 1, day: 1)) ?? today
        let daysSinceStartOfYear = calendar.dateComponents([.day], from: startOfYear, to: today).day ?? 0

        return daysSinceStartOfYear % allQuestions.count
    }

    private func resetAnsweredFlagIfNeeded() {
        let lastAnswerDate = UserDefaults.standard.object(forKey: "lastAnsweredDate") as? Date
        let calendar = Calendar.current
        if let lastDate = lastAnswerDate {
            if !calendar.isDateInToday(lastDate) {
                showFeedback = false
                feedbackMessage = ""
            }
        }
    }

    private func checkAnswer(_ userAnswer: Bool) {
        let currentIndex = getCurrentDayIndex()
        let currentQuestion = allQuestions[currentIndex]

        if userAnswer == currentQuestion.answer {
            feedbackMessage = "You are correct!"
        } else {
            feedbackMessage = "Sorry, that's incorrect."
        }

        showFeedback = true

        DispatchQueue.main.asyncAfter(deadline: .now() + 4) {
            showFeedback = false
            feedbackMessage = ""
        }

        UserDefaults.standard.set(Date(), forKey: "lastAnsweredDate")
    }

    var body: some View {
        let currentIndex = getCurrentDayIndex()
        let currentQuestion = allQuestions[currentIndex]

        ZStack {
            Text("")
                .frame(minWidth: 100, maxWidth: .infinity, minHeight: 100, maxHeight: .infinity)
                .background {
                    Color.green.opacity(0.3)
                        .ignoresSafeArea()
                }
            VStack {
                Spacer()
                Text("Question of the Day")
                    .font(.custom("Funnel Display", size: 34))
                    .padding()

                Text(currentQuestion.question)
                    .font(.custom("Funnel Display", size: 22))
                    .padding()

                HStack {
                    Spacer()

                    Button(action: {
                        checkAnswer(true)
                    }) {
                        Text("  True   ")
                            .font(.custom("Funnel Display", size: 18))
                            .padding()
                            .background(Color.green)
                            .cornerRadius(10)
                            .foregroundColor(.white)
                    }

                    Spacer()

                    Button(action: {
                        checkAnswer(false)
                    }) {
                        Text("  False   ")
                            .font(.custom("Funnel Display", size: 18))
                            .padding()
                            .background(Color.red)
                            .cornerRadius(10)
                            .foregroundColor(.white)
                    }

                    Spacer()
                }

                if showFeedback {
                    Text(feedbackMessage)
                        .font(.custom("Funnel Display", size: 22))
                        .padding()
                        .foregroundColor(feedbackMessage == "You are correct!" ? .green : .red)
                }

                Spacer()
                    .frame(height: 350)
            }
            .onAppear {
                resetAnsweredFlagIfNeeded()
            }
            Text("")
                .background {
                    Color.green.opacity(0.3)
                        .ignoresSafeArea()
                }
        }
    }
}

#Preview {
    QotdView()
}
