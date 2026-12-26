# subagents

Antigravity demo for a file-based custom subagent. The `security-triage` skill does not define a specialist at runtime. It invokes the saved `security-reviewer` agent, waits for that review, and then presents a release verdict.

## What this project shows

1. A skill tells the main agent how to run the workflow.
2. The main agent skips `define_subagent` because `security-reviewer` already exists on disk.
3. The main agent calls `invoke_subagent` with `TypeName: "security-reviewer"`.
4. The subagent starts with a blank context, reviews the target file, and returns findings.
5. The main agent waits, then classifies the result as `Can be released`, `Fix before merge`, or `Blocking for release`.

## Project layout

```text
subagents/
├── README.md
├── .agents/
│   ├── skills/
│   │   └── security-triage/
│   │       └── SKILL.md                 # Skill that invokes the saved reviewer
│   └── agents/
│       └── security-reviewer.md         # Persistent read-only custom subagent
└── sample_apps/
    └── UserService.java                 # Sample JDBC file used as the default review target
```

## Components

### Skill: `security-triage`

Path: `.agents/skills/security-triage/SKILL.md`

The skill tells the main agent to:

1. Use the file path from the prompt, or default to `sample_apps/UserService.java`.
2. Call `invoke_subagent` with:
   - `TypeName: "security-reviewer"`
   - `Role: "Security-reviewer"`
   - `Workspace: "inherit"`
   - a self-contained prompt that includes the target file path
3. Wait for the subagent report.
4. Present the findings and a release verdict.

### Subagent: `security-reviewer`

Path: `.agents/agents/security-reviewer.md`

This is a read-only specialist. It can use `view_file` and `grep_search`, and command execution is off. It reports security findings with line numbers, the matching code, the vulnerability, and a suggested change.

### Sample target

Path: `sample_apps/UserService.java`

This Java JDBC helper is the default file for the demo. It includes review-worthy issues such as a hardcoded database password and plaintext password handling.

## Prerequisites

- Antigravity CLI (`agy`) installed
- A working model for the CLI, such as a Gemini API key with `"modelProvider": "gemini"` or a signed-in Antigravity account
- Start the CLI from this project directory so Antigravity can discover `.agents/`

## Run the demo

1. Start Antigravity CLI from this directory:

```bash
cd /Users/nitinthakur/dev/github/subagents
agy
```

2. If you edited the skill or agent files in an existing session, reload them:

```text
/skills reload
```

or start a new conversation with `/clear`.

3. Run the skill:

```text
Run the security-triage skill on sample_apps/UserService.java
```

You can also type `/security-triage`.

4. While the subagent is running, inspect it:

```text
/agents
```

Highlight `security-reviewer`, press Enter to open its log, then press Esc to return.

## Expected behavior

- The main agent should invoke `security-reviewer`, not review the file itself.
- `/agents` should show `security-reviewer` as `running`, then `done`.
- The final chat reply should include the subagent findings and one of these verdicts:
  - `Can be released`
  - `Fix before merge`
  - `Blocking for release`

If the CLI says the subagent was not found, check that `TypeName` is exactly `security-reviewer` and that the agent file is at `.agents/agents/security-reviewer.md`.
