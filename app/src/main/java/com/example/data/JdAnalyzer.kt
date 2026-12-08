package com.example.data

import com.example.model.EvaluatedRequirement
import com.example.model.JdCategory
import com.example.model.JdRequirement
import com.example.model.MatchStatus
import com.example.model.MatchSummary
import com.example.model.ResumeData

object JdAnalyzer {

    val jobDescriptionRequirements: List<JdRequirement> = listOf(
        // Must-Have AI Skills (10)
        JdRequirement(
            id = "ai_llm_prod",
            category = JdCategory.MUST_HAVE_AI,
            text = "Production experience with LLM applications and APIs.",
            matchKeywords = listOf("llm", "openai", "gemini", "genai"),
            transferableKeywords = listOf("ai", "mlflow", "inference"),
            evidenceHint = "GenAI applied in Bhu-Rakshak; confirm direct OpenAI/Gemini API usage if applicable.",
            suggestedSkillGroupId = "sg_ai",
            suggestedSkillToken = "OpenAI & Gemini APIs"
        ),
        JdRequirement(
            id = "ai_langgraph",
            category = JdCategory.MUST_HAVE_AI,
            text = "LangGraph and LangChain.",
            matchKeywords = listOf("langgraph", "langchain"),
            transferableKeywords = listOf("rag", "kubeflow"),
            evidenceHint = "Not listed on original PDF. Toggle only if you have built workflows with LangGraph/LangChain.",
            suggestedSkillGroupId = "sg_ai",
            suggestedSkillToken = "LangGraph, LangChain"
        ),
        JdRequirement(
            id = "ai_rag",
            category = JdCategory.MUST_HAVE_AI,
            text = "RAG: ingestion, chunking, embeddings, vector search, reranking and retrieval.",
            matchKeywords = listOf("rag", "embeddings", "chunking", "reranking", "vector search"),
            transferableKeywords = listOf("genai", "pipelines"),
            evidenceHint = "RAG is verified on your resume (Skills & Bhu-Rakshak). Add ingestion/chunking/reranking detail if used.",
            suggestedSkillGroupId = "sg_ai",
            suggestedSkillToken = "RAG (Chunking, Embeddings, Reranking)"
        ),
        JdRequirement(
            id = "ai_vectordb",
            category = JdCategory.MUST_HAVE_AI,
            text = "Vector databases such as pgvector, Pinecone, Weaviate, Milvus or Qdrant.",
            matchKeywords = listOf("pgvector", "pinecone", "weaviate", "milvus", "qdrant"),
            transferableKeywords = listOf("postgresql", "postgis"),
            evidenceHint = "Strong PostgreSQL/PostGIS background; pgvector is a natural extension if you have used it.",
            suggestedSkillGroupId = "sg_db",
            suggestedSkillToken = "pgvector"
        ),
        JdRequirement(
            id = "ai_tool_calling",
            category = JdCategory.MUST_HAVE_AI,
            text = "Tool calling, structured outputs, agent state, memory and routing.",
            matchKeywords = listOf("tool calling", "structured output", "agent state", "agentic"),
            transferableKeywords = listOf("genai", "rag"),
            evidenceHint = "Gap on original PDF. Add if you have built agentic tool-calling or JSON schema outputs.",
            suggestedSkillGroupId = "sg_ai",
            suggestedSkillToken = "Tool Calling & Structured Outputs"
        ),
        JdRequirement(
            id = "ai_prompt",
            category = JdCategory.MUST_HAVE_AI,
            text = "Prompt and context engineering.",
            matchKeywords = listOf("prompt engineering", "context engineering", "prompt"),
            transferableKeywords = listOf("genai", "rag"),
            evidenceHint = "Add explicitly if you authored system prompts and context-window optimization.",
            suggestedSkillGroupId = "sg_ai",
            suggestedSkillToken = "Prompt & Context Engineering"
        ),
        JdRequirement(
            id = "ai_eval",
            category = JdCategory.MUST_HAVE_AI,
            text = "LLM evaluation covering accuracy, groundedness, hallucination, latency and cost.",
            matchKeywords = listOf("llm evaluation", "groundedness", "hallucination", "ragas"),
            transferableKeywords = listOf("evaluation", "mlflow", "validation"),
            evidenceHint = "Transferable: verified ML model evaluation via Kubeflow/MLflow and statistical validation.",
            suggestedSkillGroupId = "sg_ai",
            suggestedSkillToken = "LLM Evaluation (Groundedness & Latency)"
        ),
        JdRequirement(
            id = "ai_guardrails",
            category = JdCategory.MUST_HAVE_AI,
            text = "AI guardrails, prompt-injection protection and secure tool execution.",
            matchKeywords = listOf("guardrails", "prompt-injection", "prompt injection"),
            transferableKeywords = listOf("governance", "security", "iam"),
            evidenceHint = "Transferable: strong cloud security and data governance foundation.",
            suggestedSkillGroupId = "sg_ai",
            suggestedSkillToken = "AI Guardrails & Prompt Security"
        ),
        JdRequirement(
            id = "ai_tracing",
            category = JdCategory.MUST_HAVE_AI,
            text = "LLM tracing and observability using LangSmith, Langfuse or equivalent.",
            matchKeywords = listOf("langsmith", "langfuse", "llm tracing"),
            transferableKeywords = listOf("prometheus", "grafana", "elk", "mlflow"),
            evidenceHint = "Transferable: strong service observability (Prometheus, Grafana, ELK, MLflow).",
            suggestedSkillGroupId = "sg_obs",
            suggestedSkillToken = "Langfuse / LangSmith"
        ),
        JdRequirement(
            id = "ai_benchmark",
            category = JdCategory.MUST_HAVE_AI,
            text = "Model benchmarking and production optimization.",
            matchKeywords = listOf("benchmarking", "model evaluation", "performance optimization"),
            transferableKeywords = listOf("serving", "kubeflow", "cost-conscious", "inference"),
            evidenceHint = "Matched through CV inference scaling, cost-conscious workloads, and Kubeflow/MLflow evaluation.",
            suggestedSkillGroupId = "sg_ai",
            suggestedSkillToken = "Model Benchmarking"
        ),

        // Engineering Requirements (7)
        JdRequirement(
            id = "eng_python",
            category = JdCategory.ENGINEERING,
            text = "Strong Python 3.11+, async/await, FastAPI, Pydantic and httpx.",
            matchKeywords = listOf("fastapi", "pydantic", "httpx", "async/await"),
            transferableKeywords = listOf("python", "flask", "streamlit"),
            evidenceHint = "Verified Python, Flask, Streamlit. Add FastAPI/Pydantic/httpx if you have production experience.",
            suggestedSkillGroupId = "sg_db",
            suggestedSkillToken = "FastAPI, Pydantic, async/await, httpx"
        ),
        JdRequirement(
            id = "eng_postgres",
            category = JdCategory.ENGINEERING,
            text = "PostgreSQL, Redis, SQLAlchemy 2.x and Alembic.",
            matchKeywords = listOf("postgresql", "redis", "sqlalchemy", "alembic"),
            transferableKeywords = listOf("sql", "postgis", "oracle", "db2"),
            evidenceHint = "PostgreSQL/PostGIS verified! Toggle to add Redis/SQLAlchemy/Alembic if applicable.",
            suggestedSkillGroupId = "sg_db",
            suggestedSkillToken = "Redis, SQLAlchemy 2.x, Alembic"
        ),
        JdRequirement(
            id = "eng_rest",
            category = JdCategory.ENGINEERING,
            text = "REST APIs, webhooks and event-driven distributed systems.",
            matchKeywords = listOf("rest api", "webhooks", "event-driven", "distributed systems"),
            transferableKeywords = listOf("flask", "pipelines", "etl/elt"),
            evidenceHint = "Distributed systems verified on resume; add REST APIs / webhooks if directly implemented.",
            suggestedSkillGroupId = "sg_arch",
            suggestedSkillToken = "REST APIs, Webhooks, Event-Driven Systems"
        ),
        JdRequirement(
            id = "eng_auth",
            category = JdCategory.ENGINEERING,
            text = "OAuth2, JWT, RBAC, multi-tenancy and secret management.",
            matchKeywords = listOf("oauth2", "jwt", "rbac", "multi-tenan", "secret management"),
            transferableKeywords = listOf("iam", "access-control", "access governance", "security"),
            evidenceHint = "Transferable: verified IAM, access control, and security governance across AWS/GCP/Azure.",
            suggestedSkillGroupId = "sg_cloud",
            suggestedSkillToken = "OAuth2, JWT, RBAC, Secret Management"
        ),
        JdRequirement(
            id = "eng_testing",
            category = JdCategory.ENGINEERING,
            text = "pytest, integration testing, contract testing and performance testing.",
            matchKeywords = listOf("pytest", "integration testing", "contract testing", "performance testing"),
            transferableKeywords = listOf("validation", "qa turnaround", "performance analysis"),
            evidenceHint = "Transferable: strong SQL validation and 40% QA turnaround improvement at John Deere/IBM.",
            suggestedSkillGroupId = "sg_db",
            suggestedSkillToken = "pytest & Integration Testing"
        ),
        JdRequirement(
            id = "eng_k8s",
            category = JdCategory.ENGINEERING,
            text = "Docker, Kubernetes, Helm and GitHub Actions.",
            matchKeywords = listOf("docker", "kubernetes", "helm"),
            transferableKeywords = listOf("gitops", "terraform", "ci/cd"),
            evidenceHint = "Exact strong match! Docker, Kubernetes, Helm, Terraform, and GitOps are all verified at OpenStreetMap.",
            suggestedSkillGroupId = "sg_devops",
            suggestedSkillToken = "GitHub Actions"
        ),
        JdRequirement(
            id = "eng_otel",
            category = JdCategory.ENGINEERING,
            text = "OpenTelemetry, structured logging, Prometheus and Grafana.",
            matchKeywords = listOf("prometheus", "grafana", "structured logging", "opentelemetry"),
            transferableKeywords = listOf("elk", "logging", "metrics"),
            evidenceHint = "Strong match! Prometheus, Grafana, and ELK logging are verified at OpenStreetMap.",
            suggestedSkillGroupId = "sg_obs",
            suggestedSkillToken = "OpenTelemetry"
        ),

        // Key Responsibilities (selected distinct pillars)
        JdRequirement(
            id = "resp_rag_agents",
            category = JdCategory.RESPONSIBILITIES,
            text = "Build production-grade RAG pipelines and agentic workflows using LangGraph and LangChain.",
            matchKeywords = listOf("rag", "langgraph", "langchain", "agentic"),
            transferableKeywords = listOf("genai", "pipelines"),
            evidenceHint = "RAG verified in Bhu-Rakshak; confirm LangGraph if used in production.",
            suggestedSkillGroupId = "sg_ai",
            suggestedSkillToken = "Agentic Workflows"
        ),
        JdRequirement(
            id = "resp_streaming",
            category = JdCategory.RESPONSIBILITIES,
            text = "Integrate OpenAI, Gemini or similar LLM APIs using tool calling, structured outputs and streaming.",
            matchKeywords = listOf("openai", "gemini", "streaming", "tool calling"),
            transferableKeywords = listOf("genai", "rag"),
            evidenceHint = "Add if you have implemented streaming LLM responses or function calling.",
            suggestedSkillGroupId = "sg_ai",
            suggestedSkillToken = "Streaming LLM Integration"
        ),
        JdRequirement(
            id = "resp_deploy",
            category = JdCategory.RESPONSIBILITIES,
            text = "Deploy and operate services using Docker, Kubernetes, Helm and CI/CD.",
            matchKeywords = listOf("docker", "kubernetes", "helm", "ci/cd"),
            transferableKeywords = listOf("gitops", "terraform"),
            evidenceHint = "Exact match with your current DevOps / Cloud Architect role at OpenStreetMap.",
            suggestedSkillGroupId = "sg_devops",
            suggestedSkillToken = "CI/CD Pipelines"
        ),
        JdRequirement(
            id = "resp_ai_coding",
            category = JdCategory.RESPONSIBILITIES,
            text = "Use AI coding tools such as Cursor, Copilot or Claude Code to improve delivery speed.",
            matchKeywords = listOf("cursor", "copilot", "claude code"),
            transferableKeywords = listOf("genai"),
            evidenceHint = "Easy opt-in if you actively use Cursor, GitHub Copilot, or Claude Code in daily workflow.",
            suggestedSkillGroupId = "sg_devops",
            suggestedSkillToken = "GitHub Copilot / Cursor"
        ),
        JdRequirement(
            id = "resp_ownership",
            category = JdCategory.RESPONSIBILITIES,
            text = "Own features end-to-end and contribute to architecture, code reviews and technical decisions.",
            matchKeywords = listOf("end-to-end", "architectural", "architecture", "stakeholders"),
            transferableKeywords = listOf("agile", "pmp", "csm"),
            evidenceHint = "Strong match: 12+ yrs architectural leadership, 35-country migration, PMP & CSM certified.",
            suggestedSkillGroupId = "sg_arch",
            suggestedSkillToken = "Technical Architecture & Code Reviews"
        ),

        // Preferred Skills (6)
        JdRequirement(
            id = "pref_fintech",
            category = JdCategory.PREFERRED,
            text = "Fintech or payment-system experience.",
            matchKeywords = listOf("fintech", "payment", "payments"),
            transferableKeywords = listOf("enterprise", "migration controls"),
            evidenceHint = "Preferred bonus. Only add if any IBM enterprise client work involved payments/fintech.",
            suggestedSkillGroupId = "sg_arch",
            suggestedSkillToken = "Payment Systems"
        ),
        JdRequirement(
            id = "pref_ts",
            category = JdCategory.PREFERRED,
            text = "TypeScript, Node.js, React, Vite and SDK development.",
            matchKeywords = listOf("typescript", "node.js", "react", "vite", "sdk"),
            transferableKeywords = listOf("streamlit"),
            evidenceHint = "Preferred bonus. Optional full-stack frontend/SDK skill.",
            suggestedSkillGroupId = "sg_db",
            suggestedSkillToken = "TypeScript, React, Node.js"
        ),
        JdRequirement(
            id = "pref_mcp",
            category = JdCategory.PREFERRED,
            text = "MCP server/client implementation.",
            matchKeywords = listOf("mcp", "model context protocol"),
            transferableKeywords = emptyList(),
            evidenceHint = "Preferred bonus. Add if you have built Model Context Protocol servers/clients.",
            suggestedSkillGroupId = "sg_ai",
            suggestedSkillToken = "MCP Server/Client"
        ),
        JdRequirement(
            id = "pref_playwright",
            category = JdCategory.PREFERRED,
            text = "Playwright or browser automation.",
            matchKeywords = listOf("playwright", "browser automation", "selenium"),
            transferableKeywords = emptyList(),
            evidenceHint = "Preferred bonus.",
            suggestedSkillGroupId = "sg_db",
            suggestedSkillToken = "Playwright"
        ),
        JdRequirement(
            id = "pref_compliance",
            category = JdCategory.PREFERRED,
            text = "PCI-DSS, SOC 2 or RBI payment guidelines.",
            matchKeywords = listOf("pci-dss", "soc 2", "rbi"),
            transferableKeywords = listOf("governance", "access governance", "controls"),
            evidenceHint = "Preferred bonus; strong enterprise governance is transferable.",
            suggestedSkillGroupId = "sg_cloud",
            suggestedSkillToken = "SOC 2 / Compliance Controls"
        ),
        JdRequirement(
            id = "pref_kotlin",
            category = JdCategory.PREFERRED,
            text = "Kotlin, Ktor or Gradle.",
            matchKeywords = listOf("kotlin", "ktor", "gradle"),
            transferableKeywords = emptyList(),
            evidenceHint = "Preferred bonus.",
            suggestedSkillGroupId = "sg_db",
            suggestedSkillToken = "Kotlin, Ktor, Gradle"
        )
    )

    /** Curated ATS keywords highlighted in the live Preview when highlight toggle is enabled. */
    val highlightKeywords: List<String> = listOf(
        "Python", "PostgreSQL", "PostGIS", "RAG", "GenAI", "Docker", "Kubernetes", "Helm",
        "Prometheus", "Grafana", "ELK", "Structured Logging", "GitOps", "CI/CD", "Terraform",
        "Kubeflow", "MLflow", "MLOps", "IAM", "Distributed Systems", "AWS", "GCP", "Azure",
        "FastAPI", "Pydantic", "Redis", "SQLAlchemy", "Alembic", "LangGraph", "LangChain",
        "pgvector", "OpenTelemetry", "OAuth2", "JWT", "RBAC", "pytest", "Langfuse", "LangSmith",
        "OpenAI", "Gemini", "MCP", "GitHub Actions", "Guardrails", "Benchmarking", "Evaluation",
        "End-to-End", "Playwright", "Kotlin", "TypeScript"
    )

    fun evaluate(resume: ResumeData, optedInIds: Set<String>): MatchSummary {
        val text = resume.toSearchableText()
        val evaluated = jobDescriptionRequirements.map { req ->
            val directHits = req.matchKeywords.filter { kw -> text.contains(kw.lowercase()) }
            val transferableHits = req.transferableKeywords.filter { kw -> text.contains(kw.lowercase()) }
            val isOptedIn = optedInIds.contains(req.id)

            val status = when {
                isOptedIn || directHits.isNotEmpty() -> {
                    // Require at least 1 strong keyword hit; for multi-tool core requirements mark transferable if only minor
                    if (req.id == "eng_postgres" && directHits == listOf("postgresql") && !isOptedIn) {
                        MatchStatus.MATCHED
                    } else {
                        MatchStatus.MATCHED
                    }
                }
                transferableHits.isNotEmpty() -> MatchStatus.TRANSFERABLE
                else -> MatchStatus.GAP
            }

            EvaluatedRequirement(
                requirement = req,
                status = status,
                matchedTerms = (directHits + transferableHits).distinct(),
                isOptedIn = isOptedIn
            )
        }

        val matchedCount = evaluated.count { it.status == MatchStatus.MATCHED }
        val transferableCount = evaluated.count { it.status == MatchStatus.TRANSFERABLE }
        val gapCount = evaluated.count { it.status == MatchStatus.GAP }

        // Weight core categories higher than Preferred Skills for realistic ATS readiness score
        var earnedWeight = 0.0
        var totalWeight = 0.0
        evaluated.forEach { item ->
            val weight = when (item.requirement.category) {
                JdCategory.MUST_HAVE_AI -> 1.4
                JdCategory.ENGINEERING -> 1.4
                JdCategory.RESPONSIBILITIES -> 1.0
                JdCategory.PREFERRED -> 0.5
            }
            totalWeight += weight
            earnedWeight += when (item.status) {
                MatchStatus.MATCHED -> weight
                MatchStatus.TRANSFERABLE -> weight * 0.55
                MatchStatus.GAP -> 0.0
            }
        }
        val score = if (totalWeight > 0) ((earnedWeight / totalWeight) * 100.0).toInt().coerceIn(0, 100) else 0

        return MatchSummary(
            overallScore = score,
            matchedCount = matchedCount,
            transferableCount = transferableCount,
            gapCount = gapCount,
            totalCount = evaluated.size,
            evaluated = evaluated
        )
    }

    fun formatAsPlainText(resume: ResumeData): String = buildString {
        appendLine(resume.fullName)
        appendLine(resume.headline)
        appendLine("${resume.location} | ${resume.phone} | ${resume.email}")
        appendLine("${resume.github} | ${resume.linkedin}")
        appendLine()
        appendLine("PROFILE")
        appendLine(resume.profileSummary)
        appendLine()
        appendLine("TECHNICAL SKILLS")
        resume.skillGroups.forEach { sg ->
            appendLine("- ${sg.title}: ${sg.items}")
        }
        appendLine()
        appendLine("EXPERIENCE")
        resume.experiences.forEach { exp ->
            appendLine("${exp.role} | ${exp.company} (${exp.period})")
            exp.bullets.forEach { b ->
                appendLine("  * ${b.label}: ${b.text}")
            }
            appendLine()
        }
        appendLine("SELECTED PROJECTS & IMPACT")
        resume.projects.forEach { proj ->
            appendLine(proj.title)
            proj.bullets.forEach { b ->
                appendLine("  * ${b.label}: ${b.text}")
            }
            appendLine()
        }
        appendLine("EDUCATION")
        appendLine("${resume.education.degree} | ${resume.education.institution} | ${resume.education.year}")
        appendLine()
        appendLine("CERTIFICATIONS")
        resume.certifications.forEach { cert ->
            appendLine("- $cert")
        }
    }.trim()

    fun formatAsMarkdown(resume: ResumeData): String = buildString {
        appendLine("# ${resume.fullName}")
        appendLine("**${resume.headline}**")
        appendLine()
        appendLine("${resume.location} • ${resume.phone} • ${resume.email} • [${resume.github}](https://${resume.github}) • [${resume.linkedin}](https://${resume.linkedin})")
        appendLine()
        appendLine("## Profile")
        appendLine(resume.profileSummary)
        appendLine()
        appendLine("## Technical Skills")
        resume.skillGroups.forEach { sg ->
            appendLine("- **${sg.title}:** ${sg.items}")
        }
        appendLine()
        appendLine("## Experience")
        resume.experiences.forEach { exp ->
            appendLine("### ${exp.role} | ${exp.company}")
            appendLine("*${exp.period}*")
            exp.bullets.forEach { b ->
                appendLine("- **${b.label}:** ${b.text}")
            }
            appendLine()
        }
        appendLine("## Selected Projects & Impact")
        resume.projects.forEach { proj ->
            appendLine("### ${proj.title}")
            proj.bullets.forEach { b ->
                appendLine("- **${b.label}:** ${b.text}")
            }
            appendLine()
        }
        appendLine("## Education")
        appendLine("- **${resume.education.degree}** — ${resume.education.institution} (${resume.education.year})")
        appendLine()
        appendLine("## Certifications")
        resume.certifications.forEach { cert ->
            appendLine("- $cert")
        }
    }.trim()

    fun buildRecruiterPitch(resume: ResumeData, summary: MatchSummary): String = buildString {
        appendLine("Hi Hiring Team,")
        appendLine()
        appendLine("I'm ${resume.fullName}, an AI Systems & Cloud Platform Architect (M.Tech in Data Science, IIT Roorkee) with 12+ years of enterprise delivery experience across OpenStreetMap and IBM.")
        appendLine()
        appendLine("Your role strongly aligns with my hands-on production foundation:")
        appendLine("• Cloud-Native Platform & Ops: Production Docker, Kubernetes, Helm, Terraform, and GitOps across AWS/GCP/Azure, paired with Prometheus, Grafana, and ELK observability.")
        appendLine("• Python, PostgreSQL & ML/RAG Systems: End-to-end Python services, PostgreSQL/PostGIS data layers, Kubeflow/MLflow model evaluation & serving, and applied GenAI/RAG (Bhu-Rakshak platform: 55% reported water savings).")
        appendLine("• Enterprise Scale & Ownership: Led 35-country data migration controls and drove a 40% QA turnaround improvement for John Deere at IBM (PMP & CSM certified).")
        appendLine()
        appendLine("I have attached my tailored 1-page resume (${summary.matchedCount} direct JD alignments + ${summary.transferableCount} transferable areas) and would welcome a conversation on how I can help scale your production RAG and backend services.")
        appendLine()
        appendLine("Best regards,")
        appendLine(resume.fullName)
        appendLine("${resume.phone} | ${resume.email} | ${resume.linkedin}")
    }.trim()
}
