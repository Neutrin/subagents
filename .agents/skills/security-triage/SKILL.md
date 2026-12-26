---
name: security-triage
description: Runs a security reviewer by delegating file inspection to custom built sub agent. Use when user want to do security triage or wants to demonstrate invoking a file based custom sub agent
---

# Security Triage Skill

Follow this procedure defined under this custom subagent to do security review. name of the custom sub agent is **security-reviewer** and is defined under the path **.agents/agents/security-reviewer.md**

# Identify the target file 
Identify the path of the file provided either from the command line and if no such path is provided default back to `sample_apps/UserService.java`

# Invoke the subagent 
Provide clear guidelines to the custom subagent to run the review 
Do not call 'define_subagent' under any condition 
call 'invoke_subagent' with parameters
'TypeName': 'security-reviewer' 
'Role': 'Security-reviewer'
'Workspace': 'inherit'
'Prompt': Call the subagent with explicitly passing the file name with its absolute path to it for security review and ask for all the security finding rated from highest to lowest 

# wait for the results
Do not invoke any other tool and wait for the results of **security-reviewer** to complete its review. Once the review is completed present the finding to users according to the format the subagent replies. Also differentiate the findings according to 
'Can be released'
'Blocking for release'
'Fix before merge'