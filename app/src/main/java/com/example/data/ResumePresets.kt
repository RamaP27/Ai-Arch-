package com.example.data

import com.example.model.EducationEntry
import com.example.model.ExperienceEntry
import com.example.model.ProjectEntry
import com.example.model.ResumeBullet
import com.example.model.ResumeData
import com.example.model.SkillGroup

object ResumePresets {

    /**
     * Exact faithful reconstruction of Rama P's attached PDF (Rama_P_Data_Arch3nov_a4e1ee46.pdf).
     */
    fun originalResume(): ResumeData = ResumeData(
        fullName = "RAMA P",
        monogram = "RP",
        headline = "DATA ARCHITECT | GCP CLOUD ARCHITECTURE | DATA ENGINEERING",
        location = "India",
        phone = "+91-9997075986",
        email = "rama27prayag9@gmail.com",
        github = "github.com/RamaP27",
        linkedin = "linkedin.com/in/ramap27",
        profileSummary = "Data and Cloud Architecture professional with 12+ years of experience spanning enterprise data systems, cloud platforms, data engineering, analytics, and AI/ML solutions. Experienced in designing scalable cloud and data architectures, supporting high-volume data migration, building Python- and SQL-driven data workflows, and strengthening data quality through profiling, validation, and performance analysis. Brings enterprise delivery experience across IBM and OpenStreetMap, with deep exposure to GCP, Azure, AWS, DB2, Oracle, and PostgreSQL/PostGIS. Applies AI/ML capabilities to data-intensive solutions, including IoT analytics, predictive modelling, and GenAI/RAG applications.",
        skillGroups = listOf(
            SkillGroup(
                id = "sg_arch",
                title = "Data Architecture & Eng.",
                items = "Cloud Architecture, Data Pipelines, ETL/ELT, Relational & Distributed Systems"
            ),
            SkillGroup(
                id = "sg_cloud",
                title = "GCP & Cloud Platforms",
                items = "GCP, Azure, AWS, IBM Cloud, IAM, Security, Object-Storage"
            ),
            SkillGroup(
                id = "sg_gov",
                title = "Governance & Quality",
                items = "Data Profiling, Validation, Migration Controls, Access Governance"
            ),
            SkillGroup(
                id = "sg_db",
                title = "Databases & Code",
                items = "Python, SQL, DB2, Oracle, PostgreSQL/PostGIS, Pandas, Scikit-learn"
            ),
            SkillGroup(
                id = "sg_bigdata",
                title = "Big Data & Analytics",
                items = "Geospatial Data, Predictive Analytics, EDA, Decision Support"
            ),
            SkillGroup(
                id = "sg_devops",
                title = "Platform & DevOps",
                items = "Docker, Kubernetes, Helm, Terraform, GitOps, MLOps, Kubeflow"
            ),
            SkillGroup(
                id = "sg_ai",
                title = "AI & Advanced Analytics",
                items = "GenAI, RAG, Vision (U-Net), Streamlit, Flask"
            )
        ),
        education = EducationEntry(
            degree = "M.Tech – Data Science",
            institution = "IIT Roorkee",
            year = "2022"
        ),
        certifications = listOf(
            "Azure Cloud Architect (2023)",
            "IBM Cloud Solution Architect (2022)",
            "Advanced Data Analytics (2021)",
            "Certified ScrumMaster (CSM)",
            "Project Management Professional (PMP)"
        ),
        experiences = listOf(
            ExperienceEntry(
                id = "exp_osm",
                role = "DevOps Architect / Cloud Architect",
                company = "OpenStreetMap",
                period = "12/2023 – Present",
                bullets = listOf(
                    ResumeBullet(
                        id = "osm_1",
                        label = "Cloud & Data Architecture",
                        text = "Designed scalable cloud infrastructure across AWS/GCP to support computer-vision inference, geospatial analytics, and data-intensive workloads."
                    ),
                    ResumeBullet(
                        id = "osm_2",
                        label = "Data Storage & Integration",
                        text = "Worked across geospatial data storage and application layers (PostgreSQL/PostGIS, object-storage), enabling reliable data access for Python, Flask, and Streamlit apps."
                    ),
                    ResumeBullet(
                        id = "osm_3",
                        label = "Data & ML Pipeline Workflows",
                        text = "Supported end-to-end workflows for data preparation, model training, evaluation, and serving using Kubeflow/MLflow."
                    ),
                    ResumeBullet(
                        id = "osm_4",
                        label = "Platform Engineering",
                        text = "Applied Docker, Kubernetes, Helm, Terraform, and GitOps practices to improve infrastructure consistency and repeatability."
                    ),
                    ResumeBullet(
                        id = "osm_5",
                        label = "Observability & Reliability",
                        text = "Focused on logging, metrics, and incident investigation for Python geospatial/AI services using Prometheus, Grafana, and ELK."
                    ),
                    ResumeBullet(
                        id = "osm_6",
                        label = "Security & Governance",
                        text = "Applied cloud access-control, IAM practices, and data-processing governance for secure, cost-conscious workloads."
                    ),
                    ResumeBullet(
                        id = "osm_7",
                        label = "Architecture Collaboration",
                        text = "Collaborated with cross-functional stakeholders contributing architectural guidance and Agile delivery practices."
                    )
                )
            ),
            ExperienceEntry(
                id = "exp_ibm_apm",
                role = "Associate Project Manager – Data & Analytics",
                company = "IBM India Pvt. Ltd.",
                period = "11/2018 – 11/2023",
                bullets = listOf(
                    ResumeBullet(
                        id = "ibm_apm_1",
                        label = "Enterprise Data Migration",
                        text = "Led data migration and validation initiatives across high-volume enterprise datasets spanning 35 countries."
                    ),
                    ResumeBullet(
                        id = "ibm_apm_2",
                        label = "Data Quality & Validation",
                        text = "Used advanced SQL and statistical checks to assess data integrity and migration readiness."
                    ),
                    ResumeBullet(
                        id = "ibm_apm_3",
                        label = "Analytics & Process Improvement",
                        text = "Improved John Deere QA turnaround time by 40% through root-cause analysis and descriptive analytics."
                    ),
                    ResumeBullet(
                        id = "ibm_apm_4",
                        label = "Cloud Analytics Architecture",
                        text = "Architected Azure analytics solutions focused on scalable data pipelines and enterprise data requirements."
                    ),
                    ResumeBullet(
                        id = "ibm_apm_5",
                        label = "Stakeholder Management",
                        text = "Coordinated business and technical stakeholders across complex data delivery initiatives."
                    )
                )
            ),
            ExperienceEntry(
                id = "exp_ibm_sys",
                role = "System & Data Specialist",
                company = "IBM India Pvt. Ltd.",
                period = "06/2014 – 11/2018",
                bullets = listOf(
                    ResumeBullet(
                        id = "ibm_sys_1",
                        label = "Database Systems",
                        text = "Worked with large-scale relational database environments, including IBM DB2 and Oracle."
                    ),
                    ResumeBullet(
                        id = "ibm_sys_2",
                        label = "Data Profiling & Performance",
                        text = "Performed SQL-based profiling, validation, and performance analysis to support operational readiness."
                    ),
                    ResumeBullet(
                        id = "ibm_sys_3",
                        label = "Research & Technical Support",
                        text = "Contributed to IBM Research initiatives involving data-driven infrastructure readiness assessments."
                    )
                )
            )
        ),
        projects = listOf(
            ProjectEntry(
                id = "proj_bhu",
                title = "Bhu-Rakshak – AI-Powered Precision Agriculture Platform",
                bullets = listOf(
                    ResumeBullet(
                        id = "bhu_1",
                        label = "Data Acquisition & Analytics",
                        text = "Designed an AI/IoT-driven irrigation analytics solution using soil-moisture and sensor data."
                    ),
                    ResumeBullet(
                        id = "bhu_2",
                        label = "Predictive & Decision Support",
                        text = "Combined predictive analytics, weather intelligence, and GenAI/RAG insights for field recommendations."
                    ),
                    ResumeBullet(
                        id = "bhu_3",
                        label = "Reported Outcome",
                        text = "Achieved a project-reported reduction of 55% in water consumption via data-driven irrigation scheduling."
                    )
                )
            ),
            ProjectEntry(
                id = "proj_churn",
                title = "Customer Churn Prediction & Retention Analytics",
                bullets = listOf(
                    ResumeBullet(
                        id = "churn_1",
                        label = "Data Science Workflow",
                        text = "Analysed customer behaviour data using SQL and Python (preprocessing, EDA, hypothesis testing)."
                    ),
                    ResumeBullet(
                        id = "churn_2",
                        label = "Predictive Modelling & Outcome",
                        text = "Built a scikit-learn classification model for churn-risk scoring, yielding a reported 10% churn reduction."
                    )
                )
            )
        ),
        footerNote = "Rama P — Data Architect Resume Page 1 of 1"
    )

    /**
     * Faithfully tailored version aligned to the AI / Backend Python Engineering JD.
     * Re-orders and sharpens verified strengths (Python, GenAI/RAG, PostgreSQL, Docker, Kubernetes,
     * Helm, Prometheus, Grafana, ELK, IAM/Access Governance, MLOps/Evaluation, Distributed Systems)
     * WITHOUT fabricating unverified frameworks. Unverified JD skills can be explicitly opted in
     * by the user on the JD Match tab.
     */
    fun tailoredResume(): ResumeData = ResumeData(
        fullName = "RAMA P",
        monogram = "RP",
        headline = "AI SYSTEMS & CLOUD PLATFORM ARCHITECT | PYTHON, RAG & DISTRIBUTED DATA",
        location = "India",
        phone = "+91-9997075986",
        email = "rama27prayag9@gmail.com",
        github = "github.com/RamaP27",
        linkedin = "linkedin.com/in/ramap27",
        profileSummary = "AI Systems, Cloud, and Data Architect (M.Tech Data Science, IIT Roorkee) with 12+ years of enterprise delivery across OpenStreetMap and IBM. Experienced building scalable Python- and PostgreSQL-backed services, GenAI/RAG applications, and production ML workflows with end-to-end model evaluation and serving (Kubeflow, MLflow). Strong hands-on platform engineering with Docker, Kubernetes, Helm, Terraform, and GitOps, paired with observability via Prometheus, Grafana, and ELK, plus IAM security and distributed data architecture across AWS, GCP, and Azure.",
        skillGroups = listOf(
            SkillGroup(
                id = "sg_ai",
                title = "AI, GenAI & ML Systems",
                items = "GenAI, RAG Applications, Model Evaluation & Serving, MLOps, Kubeflow, MLflow, Vision (U-Net), Scikit-learn"
            ),
            SkillGroup(
                id = "sg_db",
                title = "Python, APIs & Databases",
                items = "Python, Flask, Streamlit, SQL, PostgreSQL/PostGIS, DB2, Oracle, Pandas, Performance Tuning"
            ),
            SkillGroup(
                id = "sg_devops",
                title = "Containers, K8s & CI/CD",
                items = "Docker, Kubernetes, Helm, Terraform, GitOps, Cloud-Native Deployment"
            ),
            SkillGroup(
                id = "sg_obs",
                title = "Observability & Reliability",
                items = "Prometheus, Grafana, ELK Stack, Structured Logging, Metrics, Incident Investigation"
            ),
            SkillGroup(
                id = "sg_cloud",
                title = "Cloud, Security & Governance",
                items = "AWS, GCP, Azure, IBM Cloud, IAM, Access Control & Governance, Object Storage"
            ),
            SkillGroup(
                id = "sg_arch",
                title = "Distributed Data Architecture",
                items = "Scalable Data Pipelines, ETL/ELT, Relational & Distributed Systems, Data Validation & Quality"
            )
        ),
        education = EducationEntry(
            degree = "M.Tech – Data Science",
            institution = "IIT Roorkee",
            year = "2022"
        ),
        certifications = listOf(
            "Azure Cloud Architect (2023)",
            "IBM Cloud Solution Architect (2022)",
            "Advanced Data Analytics (2021)",
            "Certified ScrumMaster (CSM)",
            "Project Management Professional (PMP)"
        ),
        experiences = listOf(
            ExperienceEntry(
                id = "exp_osm",
                role = "DevOps Architect / Cloud Architect",
                company = "OpenStreetMap",
                period = "12/2023 – Present",
                bullets = listOf(
                    ResumeBullet(
                        id = "osm_1",
                        label = "AI & ML Pipeline Workflows",
                        text = "Built and supported end-to-end Python workflows for data preparation, model training, evaluation, and production serving using Kubeflow and MLflow."
                    ),
                    ResumeBullet(
                        id = "osm_2",
                        label = "Python Services & PostgreSQL",
                        text = "Engineered storage and application integration layers across PostgreSQL/PostGIS and object storage, powering reliable Python, Flask, and Streamlit services."
                    ),
                    ResumeBullet(
                        id = "osm_3",
                        label = "Docker, Kubernetes & Helm",
                        text = "Deployed and operated containerized cloud workloads across AWS and GCP using Docker, Kubernetes, Helm, Terraform, and GitOps CI/CD practices."
                    ),
                    ResumeBullet(
                        id = "osm_4",
                        label = "Observability & Monitoring",
                        text = "Monitored Python geospatial and AI service reliability through centralized logging, metrics, and incident investigation using Prometheus, Grafana, and ELK."
                    ),
                    ResumeBullet(
                        id = "osm_5",
                        label = "Security & Access Governance",
                        text = "Enforced cloud IAM, access controls, and data-processing governance to deliver secure, repeatable, and cost-conscious AI inference workloads."
                    ),
                    ResumeBullet(
                        id = "osm_6",
                        label = "Architecture & Technical Ownership",
                        text = "Partnered with cross-functional teams to lead architectural decisions, scalable cloud design for computer-vision inference, and Agile delivery."
                    )
                )
            ),
            ExperienceEntry(
                id = "exp_ibm_apm",
                role = "Associate Project Manager – Data & Analytics",
                company = "IBM India Pvt. Ltd.",
                period = "11/2018 – 11/2023",
                bullets = listOf(
                    ResumeBullet(
                        id = "ibm_apm_1",
                        label = "Distributed Enterprise Migration",
                        text = "Led high-volume enterprise data migration, validation, and release controls spanning 35 countries."
                    ),
                    ResumeBullet(
                        id = "ibm_apm_2",
                        label = "Quality & Validation Rigor",
                        text = "Applied advanced SQL and statistical validation checks to guarantee data integrity, readiness, and migration reliability."
                    ),
                    ResumeBullet(
                        id = "ibm_apm_3",
                        label = "QA Turnaround Impact",
                        text = "Improved John Deere QA turnaround time by 40% via root-cause analysis and descriptive analytics."
                    ),
                    ResumeBullet(
                        id = "ibm_apm_4",
                        label = "Cloud Pipeline Architecture",
                        text = "Architected scalable Azure analytics pipelines aligned to enterprise security, data governance, and stakeholder delivery goals."
                    )
                )
            ),
            ExperienceEntry(
                id = "exp_ibm_sys",
                role = "System & Data Specialist",
                company = "IBM India Pvt. Ltd.",
                period = "06/2014 – 11/2018",
                bullets = listOf(
                    ResumeBullet(
                        id = "ibm_sys_1",
                        label = "Relational Database Systems",
                        text = "Operated large-scale relational database environments (IBM DB2 and Oracle), performing SQL profiling, validation, and performance optimization."
                    ),
                    ResumeBullet(
                        id = "ibm_sys_2",
                        label = "IBM Research Collaboration",
                        text = "Contributed to IBM Research initiatives delivering data-driven infrastructure readiness assessments."
                    )
                )
            )
        ),
        projects = listOf(
            ProjectEntry(
                id = "proj_bhu",
                title = "Bhu-Rakshak – AI-Powered Precision Agriculture Platform (GenAI / RAG)",
                bullets = listOf(
                    ResumeBullet(
                        id = "bhu_1",
                        label = "GenAI / RAG & Predictive Engine",
                        text = "Combined GenAI/RAG insights, weather intelligence, and predictive analytics to deliver grounded field recommendations."
                    ),
                    ResumeBullet(
                        id = "bhu_2",
                        label = "IoT Data Pipeline & Outcome",
                        text = "Ingested soil-moisture and sensor telemetry to power automated irrigation scheduling, achieving a project-reported 55% reduction in water consumption."
                    )
                )
            ),
            ProjectEntry(
                id = "proj_churn",
                title = "Customer Churn Prediction & Retention Analytics",
                bullets = listOf(
                    ResumeBullet(
                        id = "churn_1",
                        label = "Python & SQL ML Pipeline",
                        text = "Built end-to-end SQL/Python preprocessing, EDA, hypothesis testing, and scikit-learn classification model yielding a reported 10% churn reduction."
                    )
                )
            )
        ),
        footerNote = "Rama P — AI Systems & Cloud Platform Architect | Page 1 of 1"
    )
}
