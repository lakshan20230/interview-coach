package dev.interviewcoach.app.core

/** Career families with role-specific focus areas and offline study material. */
object CareerCatalog {
    private data class Family(val name: String, val roles: Map<String, String>,
        val basic: PreparationLesson, val advanced: PreparationLesson, val practice: PreparationLesson)

    private fun family(name: String, roles: List<String>, basic: PreparationLesson,
        advanced: PreparationLesson, practice: PreparationLesson) = Family(name,
        roles.associate { it.substringBefore("|") to it.substringAfter("|") }, basic, advanced, practice)

    private fun lesson(topic: String, question: String, explanation: String, vararg steps: String) =
        PreparationLesson(topic, question, explanation, steps.toList())

    private val families = listOf(
        family("Accounting & Finance", listOf("Accountant|financial statements", "Financial Analyst|budget variance",
            "Bookkeeper|transaction records", "Payroll Specialist|payroll accuracy", "Auditor|evidence review"),
            lesson("Financial statements", "What does an income statement show?",
                "It summarizes revenue and expenses over a period to show profit or loss."),
            lesson("Variance analysis", "How would you explain a budget variance?",
                "Compare actual and planned figures, separate volume and price effects, then explain the main drivers."),
            lesson("Month-end close", "An expense total differs from the ledger. How would you investigate?",
                "Trace the difference to its source.", "Compare the underlying entries.", "Check timing and missing items.",
                "Document the correction and reconcile again.")),
        family("Marketing & Communications", listOf("Marketing Manager|campaign planning", "Content Marketer|editorial planning",
            "Brand Manager|brand positioning", "Public Relations Specialist|media communication", "Digital Marketer|campaign measurement"),
            lesson("Audience", "How do you define a campaign audience?",
                "Use customer needs, behavior and context to identify a specific group and its goal."),
            lesson("Campaign measurement", "How would you judge a campaign beyond clicks?",
                "Connect the campaign to its objective, track conversions or qualified leads and compare with a baseline."),
            lesson("Campaign review", "A campaign gets attention but few leads. What would you change?",
                "Check the path from message to action.", "Review audience and message fit.", "Inspect the landing experience.",
                "Test one change and compare results.")),
        family("Sales & Customer Service", listOf("Sales Representative|discovery conversations",
            "Account Manager|customer relationships", "Customer Service Specialist|issue resolution",
            "Customer Success Manager|customer adoption", "Retail Associate|customer assistance"),
            lesson("Customer needs", "How do you uncover a customer's needs?",
                "Ask open questions, listen, summarize what you heard and confirm the desired outcome."),
            lesson("Objections", "How would you handle an objection about value?",
                "Clarify the concern, connect benefits to the customer's goal and agree on a useful next step."),
            lesson("Difficult conversation", "A customer is upset about a delayed order. How do you respond?",
                "Acknowledge the impact and establish the facts.", "Listen without interrupting.", "Offer realistic options.",
                "Confirm the next update.")),
        family("Human Resources", listOf("HR Generalist|employee support", "Recruiter|candidate screening",
            "Talent Acquisition Specialist|hiring coordination", "Learning Specialist|training design",
            "People Operations Specialist|onboarding"),
            lesson("Onboarding", "What makes onboarding effective?",
                "Give new employees clear expectations, practical resources and regular check-ins."),
            lesson("Training evaluation", "How would you evaluate a training program?",
                "Define the desired behavior, measure learning and check whether work outcomes improve."),
            lesson("New employee experience", "New hires report confusion during their first week. What would you do?",
                "Map the experience and find repeated gaps.", "Collect feedback from recent hires.", "Clarify owners and materials.",
                "Check results with the next group.")),
        family("Education & Training", listOf("Teacher|lesson planning", "Lecturer|course design",
            "Instructional Designer|learning activities", "Corporate Trainer|skills training", "Academic Coordinator|program scheduling"),
            lesson("Learning objectives", "What makes a learning objective useful?",
                "Describe an observable skill learners should demonstrate by the end of the lesson."),
            lesson("Assessment", "How would you check whether an assessment measures the objective?",
                "Map each task to the objective and review whether the evidence shows the intended skill."),
            lesson("Mixed learning needs", "A class progresses at different speeds. How would you adapt?",
                "Use a quick check to identify needs.", "Offer a guided example.", "Provide an extension task.",
                "Review learning evidence and adjust.")),
        family("Healthcare Administration", listOf("Medical Office Administrator|appointment coordination",
            "Hospital Administrator|service operations", "Patient Coordinator|patient communication",
            "Health Records Clerk|record accuracy", "Clinic Receptionist|front desk service"),
            lesson("Service coordination", "How do you keep appointments organized?",
                "Confirm availability, record changes accurately and communicate clear next steps."),
            lesson("Capacity planning", "How would you reduce appointment delays?",
                "Measure demand and appointment duration, find bottlenecks and coordinate changes with the team."),
            lesson("Busy front desk", "Several appointments overlap. How would you handle the queue?",
                "Confirm the schedule and communicate expected waits.", "Check available options.", "Coordinate with colleagues.",
                "Update affected visitors.")),
        family("Supply Chain & Logistics", listOf("Logistics Coordinator|shipment scheduling",
            "Supply Chain Analyst|inventory trends", "Warehouse Supervisor|warehouse workflow", "Procurement Specialist|supplier comparison",
            "Inventory Planner|stock forecasting"),
            lesson("Inventory", "What is a reorder point?",
                "It is the stock level that triggers replenishment, considering demand during lead time and a buffer."),
            lesson("Supplier performance", "How would you compare supplier reliability?",
                "Compare delivery timeliness, quality and variability over a consistent period."),
            lesson("Delayed shipment", "A key shipment is late. How would you respond?",
                "Assess the impact and alternatives.", "Confirm the revised arrival time.", "Check available stock and options.",
                "Communicate the plan to affected teams.")),
        family("Manufacturing & Quality", listOf("Production Supervisor|production scheduling",
            "Manufacturing Engineer|process improvement", "Quality Inspector|inspection records",
            "Quality Engineer|defect analysis", "Maintenance Planner|maintenance scheduling"),
            lesson("Quality checks", "Why use a consistent inspection process?",
                "Consistent checks make results comparable and help teams identify changes in quality."),
            lesson("Root cause analysis", "How would you investigate a rising defect rate?",
                "Group defects by type and timing, investigate likely causes and verify changes against the baseline."),
            lesson("Production variation", "A line produces more defects on one shift. What would you examine?",
                "Compare conditions across shifts.", "Review materials and process records.", "Observe the work with the team.",
                "Test a change and measure defects.")),
        family("Construction & Engineering", listOf("Civil Engineer|project planning", "Site Coordinator|site scheduling",
            "Quantity Surveyor|cost estimates", "Mechanical Engineer|design trade-offs", "Project Engineer|delivery coordination"),
            lesson("Project scope", "Why define scope before planning a project?",
                "Scope describes deliverables and boundaries so the team can estimate work and manage changes."),
            lesson("Schedule dependencies", "How do dependencies affect a project schedule?",
                "A dependent task may wait for another task. Identify the critical sequence and monitor delays."),
            lesson("Schedule change", "A key delivery is delayed. How would you revise the plan?",
                "Review dependent activities and options.", "Confirm the new date.", "Assess alternate sequencing.",
                "Communicate impacts and update the schedule.")),
        family("Design & Creative Arts", listOf("UX Designer|user research", "Graphic Designer|visual communication",
            "Creative Director|creative direction", "Industrial Designer|product concepts", "Animator|visual storytelling"),
            lesson("Design brief", "What information belongs in a design brief?",
                "Include the audience, goal, constraints and how success will be judged."),
            lesson("Design validation", "How would you evaluate a design concept?",
                "Test the concept with representative users, observe behavior and compare findings with the design goal."),
            lesson("Conflicting feedback", "Stakeholders disagree about a design. How would you proceed?",
                "Return to the agreed goal.", "Clarify each concern.", "Compare options against evidence.",
                "Test the strongest option and share findings.")),
        family("Media & Publishing", listOf("Journalist|story verification", "Editor|editorial review",
            "Video Producer|production planning", "Content Producer|story development", "Communications Officer|public messaging"),
            lesson("Editorial planning", "How do you decide whether a story fits an audience?",
                "Consider relevance, timeliness, evidence and the publication's purpose."),
            lesson("Source verification", "How would you verify a disputed claim?",
                "Find the original evidence, compare independent accounts and clearly describe remaining uncertainty."),
            lesson("Deadline pressure", "A story is due before a key detail is confirmed. What do you do?",
                "Separate confirmed facts from open questions.", "Contact the relevant source.", "Discuss the gap with the editor.",
                "Update or delay the claim as appropriate.")),
        family("Hospitality & Tourism", listOf("Hotel Manager|guest operations", "Front Desk Agent|guest communication",
            "Event Coordinator|event logistics", "Travel Consultant|itinerary planning", "Restaurant Manager|service planning"),
            lesson("Guest experience", "What helps make a guest interaction effective?",
                "Listen to the request, explain options clearly and confirm the next step."),
            lesson("Demand planning", "How would you prepare for a busy event weekend?",
                "Review expected demand, staffing and capacity, then plan for likely changes."),
            lesson("Booking conflict", "Two guests have the same booking. How would you respond?",
                "Verify the records and offer realistic alternatives.", "Listen to each guest.", "Check available options.",
                "Confirm the agreed solution.")),
        family("Agriculture & Environment", listOf("Agricultural Technician|field observations",
            "Farm Manager|seasonal planning", "Environmental Specialist|impact reporting", "Sustainability Analyst|resource tracking",
            "Conservation Coordinator|project coordination"),
            lesson("Resource monitoring", "Why record resource use over time?",
                "Consistent records reveal trends and help compare results across seasons or projects."),
            lesson("Impact assessment", "How would you compare two resource-saving projects?",
                "Define a shared baseline, estimate changes and note uncertainty and local conditions."),
            lesson("Water use", "Water use rises unexpectedly. How would you investigate?",
                "Check the measurements and conditions.", "Compare usage with prior periods.", "Review changes in activity.",
                "Document findings and monitor the response.")),
        family("Public Administration", listOf("Program Administrator|program delivery", "Policy Analyst|policy review",
            "Municipal Clerk|public records", "Community Coordinator|community engagement", "Grant Coordinator|grant reporting"),
            lesson("Public service", "How do you explain a service to the public?",
                "Use plain language, clear eligibility information and practical next steps."),
            lesson("Program evaluation", "How would you assess a public program?",
                "Define outcomes, compare evidence with the baseline and consider how different groups experience the service."),
            lesson("Service backlog", "A public office has a growing backlog. What would you examine?",
                "Find where work is waiting.", "Measure incoming and completed requests.", "Identify bottlenecks.",
                "Propose and monitor a practical change.")),
        family("Business & Operations", listOf("Operations Manager|process improvement", "Business Consultant|problem framing",
            "Project Manager|delivery planning", "Business Administrator|office coordination", "Management Analyst|process analysis"),
            lesson("Process mapping", "How do you map a business process?",
                "Identify the start, end, steps, owners and handoffs, then confirm the map with the people doing the work."),
            lesson("Prioritization", "How would you prioritize competing projects?",
                "Compare value, effort, dependencies and risk against agreed goals."),
            lesson("Delivery delay", "A project repeatedly misses milestones. What would you do?",
                "Review the plan and actual work.", "Identify recurring delays.", "Agree on a change with owners.",
                "Track the next milestone.")),
        family("Legal & Compliance Operations", listOf("Paralegal|case organization", "Legal Assistant|matter coordination",
            "Compliance Coordinator|policy documentation", "Contracts Administrator|contract tracking", "Court Clerk|case records"),
            lesson("Matter organization", "How do you keep a matter file organized?",
                "Use consistent labels, dates and document status so colleagues can locate the current material."),
            lesson("Deadline tracking", "How would you manage several competing deadlines?",
                "Record each deadline and dependency, confirm ownership and escalate conflicts early."),
            lesson("Missing document", "A required document is missing before a deadline. What would you do?",
                "Confirm the requirement and contact the owner.", "Check the document register.", "Request the missing item.",
                "Update the responsible colleague on timing.")),
        family("Transportation", listOf("Transport Coordinator|route scheduling", "Fleet Manager|fleet planning",
            "Dispatcher|dispatch coordination", "Transit Planner|service planning", "Transport Analyst|journey data"),
            lesson("Route planning", "What factors affect a transport schedule?",
                "Consider demand, journey time, capacity and time for predictable delays."),
            lesson("Service reliability", "How would you measure route reliability?",
                "Compare actual and scheduled times across similar journeys and examine variation."),
            lesson("Route disruption", "A route is delayed. How would you coordinate a response?",
                "Confirm the disruption and available alternatives.", "Estimate affected journeys.", "Coordinate a revised plan.",
                "Communicate updates and review the result.")),
        family("Research & Science", listOf("Research Assistant|study documentation", "Research Analyst|evidence synthesis",
            "Laboratory Coordinator|study coordination", "Research Scientist|study design", "Evaluation Specialist|outcome measurement"),
            lesson("Research questions", "What makes a research question useful?",
                "A useful question is specific, answerable and connected to a clear purpose."),
            lesson("Evidence quality", "How would you compare findings from two studies?",
                "Compare methods, samples and limitations before drawing a conclusion."),
            lesson("Conflicting findings", "Two studies reach different conclusions. How would you explain the difference?",
                "Compare their methods and context.", "Review the samples and measures.", "Identify possible sources of variation.",
                "Describe what further evidence could clarify.")),
        family("Media & Entertainment Business", listOf("Production Coordinator|production schedules",
            "Artist Manager|project coordination", "Venue Manager|venue operations", "Casting Coordinator|casting logistics"),
            lesson("Production planning", "What belongs in a production schedule?",
                "List tasks, owners, dependencies and review dates so the team can coordinate work."),
            lesson("Resource conflicts", "How would you manage two projects needing the same resource?",
                "Compare deadlines and alternatives, agree on priorities and communicate the revised plan."),
            lesson("Late delivery", "A production asset arrives late. How would you adapt?",
                "Identify affected tasks and options.", "Confirm the revised delivery time.", "Reorder independent work.",
                "Update the team and schedule.")),
        family("Sports & Recreation", listOf("Sports Coordinator|event scheduling", "Fitness Center Manager|facility operations",
            "Recreation Planner|program design", "Sports Analyst|performance reporting"),
            lesson("Program planning", "How do you plan a recreation program?",
                "Identify participants, goals, facilities, staffing and a way to collect feedback."),
            lesson("Participation trends", "How would you assess a drop in participation?",
                "Compare attendance over time, review schedule changes and ask participants about barriers."),
            lesson("Facility conflict", "Two groups need the same venue. How would you resolve the conflict?",
                "Check constraints and alternatives.", "Confirm both groups' needs.", "Compare available times and spaces.",
                "Communicate the agreed schedule.")),
        family("Other Careers", listOf("General Professional|role responsibilities", "Career Changer|transferable skills"),
            lesson("Role research", "How would you explain the main responsibilities of this role?",
                "Review the job description and connect its main responsibilities to relevant experience."),
            lesson("Decision making", "How would you make a decision with incomplete information?",
                "Identify the goal, compare options and explain assumptions before choosing a next step."),
            lesson("Workplace scenario", "Two important tasks share a deadline. How would you prioritize them?",
                "Consider impact, timing and dependencies.", "Clarify the expected outcomes.", "Compare urgency and effort.",
                "Agree on priorities and communicate the plan."))
    )

    val domains: List<PreparationDomain> = families.map { family ->
        PreparationDomain(family.name, family.roles.keys.toList(), mapOf(
            PreparationStage.BASIC to family.basic, PreparationStage.ADVANCED to family.advanced,
            PreparationStage.PRACTICAL to family.practice))
    }

    fun focus(domain: String, role: String): String =
        families.firstOrNull { it.name == domain }?.roles?.get(role) ?: "the main responsibilities of $role"

    fun matches(domain: String, role: String, query: String): Boolean {
        val searchable = "$domain $role ${focus(domain, role)}"
        return query.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            .all { searchable.contains(it, ignoreCase = true) }
    }

    fun extraPrompts(domain: PreparationDomain, role: String, stage: PreparationStage): List<Pair<String, String>> {
        val focus = focus(domain.name, role)
        val topic = domain.lessons.getValue(stage).topic
        return when (stage) {
            PreparationStage.BASIC -> listOf(
                "What should a new $role know about $focus?" to
                    "Name two foundations, explain why each matters and give a simple example.",
                "How does $topic connect to your day-to-day work?" to
                    "Describe a realistic task, the steps involved and the outcome you would expect."
            )
            PreparationStage.ADVANCED -> listOf(
                "How would you compare two approaches to $topic?" to
                    "State the goal, compare benefits and limitations, and explain your choice.",
                "How would you measure an improvement in $focus?" to
                    "Choose a baseline and a meaningful measure. Explain what could affect the result."
            )
            PreparationStage.PRACTICAL -> listOf(
                "A task involving $focus is behind schedule. What would you do first?" to
                    "Clarify the impact, identify dependencies, agree on priorities and update the team.",
                "A colleague challenges your approach to $topic. How would you respond?" to
                    "Listen to the concern, compare evidence, test an option and share the outcome."
            )
        }
    }
}
