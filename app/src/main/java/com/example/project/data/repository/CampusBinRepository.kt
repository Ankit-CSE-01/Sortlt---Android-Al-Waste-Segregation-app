package com.example.project.data.repository

import com.example.project.data.model.BinType
import com.example.project.data.model.CampusBinLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CampusBinRepository @Inject constructor() {

    // Authentic Lovely Professional University (LPU), Phagwara, Punjab campus landmarks & coordinates
    private val campusLocations = listOf(
        CampusBinLocation(
            id = "loc_lpu_1",
            name = "UniMall E-Waste & Tech Recycler Station",
            buildingName = "UniMall (Block 13)",
            floorOrSpot = "Ground Floor Lobby (Near Axis Bank ATM & Escalators)",
            binType = BinType.E_WASTE,
            acceptedItemsSummary = "Dead batteries, power banks, phone cables, old earphones & damaged adapters",
            distanceMeters = 120,
            walkingTimeMinutes = 2,
            operatingHours = "Open 24/7",
            latitude = 31.2538,
            longitude = 75.7042,
            isSpecialKiosk = true
        ),
        CampusBinLocation(
            id = "loc_lpu_2",
            name = "Block 38 CSE Dept Battery & PCB Drop Station",
            buildingName = "School of Computer Science & Engg (Block 38)",
            floorOrSpot = "1st Floor Lab Corridor (Beside IoT, AI & Robotics Lab)",
            binType = BinType.E_WASTE,
            acceptedItemsSummary = "Microcontroller boards, sensor modules, ribbon cables, Li-Po cells & RAM sticks",
            distanceMeters = 280,
            walkingTimeMinutes = 4,
            operatingHours = "8:30 AM - 6:00 PM",
            latitude = 31.2552,
            longitude = 75.7060,
            isSpecialKiosk = true
        ),
        CampusBinLocation(
            id = "loc_lpu_3",
            name = "BH-4 & BH-5 Central Mess Bio-Composter Tumbler",
            buildingName = "Boys Hostel Mess Complex (BH-4 & BH-5)",
            floorOrSpot = "Rear Kitchen Service Yard (LPU Biogas & Composting Unit)",
            binType = BinType.WET_ORGANIC,
            acceptedItemsSummary = "Mess leftovers, fruit rinds, vegetable trimmings, chapati crusts & tea leaf waste",
            distanceMeters = 330,
            walkingTimeMinutes = 4,
            operatingHours = "Open 24/7 (Direct Deposit)",
            latitude = 31.2560,
            longitude = 75.7075,
            isSpecialKiosk = false
        ),
        CampusBinLocation(
            id = "loc_lpu_4",
            name = "Block 34 Central Library Paper & Notebooks Hub",
            buildingName = "Central Library (Block 34)",
            floorOrSpot = "Ground Floor Main Reading Hall Entrance (Beside Photostat Center)",
            binType = BinType.DRY_RECYCLABLE,
            acceptedItemsSummary = "Assignment sheets, old record files, printouts, cardboard folders & clean notebooks",
            distanceMeters = 210,
            walkingTimeMinutes = 3,
            operatingHours = "8:00 AM - 11:00 PM",
            latitude = 31.2545,
            longitude = 75.7051,
            isSpecialKiosk = false
        ),
        CampusBinLocation(
            id = "loc_lpu_5",
            name = "Uni-Hospital Safe Biomedical Waste Drop",
            buildingName = "Uni-Hospital (LPU Health Centre)",
            floorOrSpot = "OPD Triage Entrance & Pharmacy Counter",
            binType = BinType.HAZARDOUS,
            acceptedItemsSummary = "Expired medicine strips, blister packs, pain spray cans, glass ampoules & antiseptic bottles",
            distanceMeters = 490,
            walkingTimeMinutes = 6,
            operatingHours = "Open 24/7 (Emergency Service)",
            latitude = 31.2518,
            longitude = 75.7022,
            isSpecialKiosk = true
        ),
        CampusBinLocation(
            id = "loc_lpu_6",
            name = "Block 28 Bio-Sciences Lab Chemical Disposal",
            buildingName = "School of Bio-Sciences & Pharmacy (Block 28)",
            floorOrSpot = "Ground Floor Rear Chemical Store & Fume Hood Bay",
            binType = BinType.HAZARDOUS,
            acceptedItemsSummary = "Chemical reagents, solvent containers, broken pipette glass & diagnostic test kits",
            distanceMeters = 360,
            walkingTimeMinutes = 5,
            operatingHours = "9:00 AM - 5:30 PM",
            latitude = 31.2526,
            longitude = 75.7031,
            isSpecialKiosk = true
        ),
        CampusBinLocation(
            id = "loc_lpu_7",
            name = "GH-2 Sanitary Safe Incinerator Drop Station",
            buildingName = "Girls Hostel Complex (GH-2)",
            floorOrSpot = "Ground Floor Common Washroom & Health Wing",
            binType = BinType.SANITARY,
            acceptedItemsSummary = "Sanitary pads (wrap in paper marked with red dot), wipes & medical cotton",
            distanceMeters = 310,
            walkingTimeMinutes = 4,
            operatingHours = "Open 24/7 (Restricted to Residents)",
            latitude = 31.2512,
            longitude = 75.7055,
            isSpecialKiosk = true
        ),
        CampusBinLocation(
            id = "loc_lpu_8",
            name = "Unipolis Amphitheatre Bottle Crusher & Cans Hub",
            buildingName = "Baldev Raj Mittal Unipolis",
            floorOrSpot = "Open Air Plaza Entrance (Near Stage Steps)",
            binType = BinType.DRY_RECYCLABLE,
            acceptedItemsSummary = "Crushed PET mineral water bottles, aluminum soft drink cans & cardboard cartons",
            distanceMeters = 180,
            walkingTimeMinutes = 2,
            operatingHours = "Open 24/7",
            latitude = 31.2532,
            longitude = 75.7048,
            isSpecialKiosk = true
        ),
        CampusBinLocation(
            id = "loc_lpu_9",
            name = "UniMall Food Court Mixed Waste & Wrappers",
            buildingName = "UniMall (Block 13)",
            floorOrSpot = "2nd Floor Food Court Tray Return & Wash Basin Area",
            binType = BinType.NON_RECYCLABLE,
            acceptedItemsSummary = "Laminated chip packets, burger foil wrappers, dirty paper plates & soiled cutlery",
            distanceMeters = 140,
            walkingTimeMinutes = 2,
            operatingHours = "10:00 AM - 11:00 PM",
            latitude = 31.2539,
            longitude = 75.7044,
            isSpecialKiosk = false
        ),
        CampusBinLocation(
            id = "loc_lpu_10",
            name = "Shanti Devi Mittal Sports Complex Plastic Kiosk",
            buildingName = "Indoor Sports Stadium & Gymnasium",
            floorOrSpot = "Main Reception Lobby (Opposite Olympic Pool)",
            binType = BinType.DRY_RECYCLABLE,
            acceptedItemsSummary = "Energy drink bottles, plastic sippers, clean protein shaker containers & paper cups",
            distanceMeters = 250,
            walkingTimeMinutes = 3,
            operatingHours = "6:00 AM - 9:30 PM",
            latitude = 31.2541,
            longitude = 75.7029,
            isSpecialKiosk = true
        ),
        CampusBinLocation(
            id = "loc_lpu_11",
            name = "LPU Agri-Farm Vermicompost & Green Depot",
            buildingName = "School of Agriculture (Field Research Unit)",
            floorOrSpot = "Polyhouse Complex Farm Gate (Campus South)",
            binType = BinType.WET_ORGANIC,
            acceptedItemsSummary = "Horticultural trimmings, dry leaves, organic harvest waste & crop stems",
            distanceMeters = 550,
            walkingTimeMinutes = 7,
            operatingHours = "7:00 AM - 6:00 PM",
            latitude = 31.2498,
            longitude = 75.7015,
            isSpecialKiosk = false
        ),
        CampusBinLocation(
            id = "loc_lpu_12",
            name = "Main Gate 1 Bus Stand Segregation Plaza",
            buildingName = "Main Gate 1 & Welcome Block",
            floorOrSpot = "Bus Terminal & Auto Stand Waiting Shed",
            binType = BinType.NON_RECYCLABLE,
            acceptedItemsSummary = "Bus tickets, gutka/pan masala pouches, soiled tissues & plastic carry bags",
            distanceMeters = 95,
            walkingTimeMinutes = 1,
            operatingHours = "Open 24/7",
            latitude = 31.2536,
            longitude = 75.7037,
            isSpecialKiosk = false
        )
    )

    private val _locationsFlow = MutableStateFlow(campusLocations)

    fun getAllLocations(): Flow<List<CampusBinLocation>> {
        return _locationsFlow.asStateFlow()
    }
}
