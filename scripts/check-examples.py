"""检查模块清单、独立应用中的重复映射以及 RAG 后端绑定。"""
from collections import defaultdict
from pathlib import Path
import re
import sys
from xml.etree import ElementTree

root = Path(__file__).resolve().parents[1]
pom = ElementTree.parse(root / "pom.xml")
modules = {node.text.strip() for node in pom.findall("./{*}modules/{*}module")}
errors = []
for module in sorted(modules):
    if not (root / module / "pom.xml").is_file():
        errors.append(f"缺少模块 {module}/pom.xml")
for path in sorted(root.glob("spring-ai-*/pom.xml")):
    module = path.parent.name
    if module not in modules:
        errors.append(f"{module} 不在根构建中")
    if "SNAPSHOT</version>" in path.read_text():
        errors.append(f"{module} 使用固定的快照依赖")
    source = path.parent / "src/main/java"
    routes = defaultdict(list)
    for file in sorted(source.rglob("*Controller.java")):
        code = file.read_text()
        prefix = re.search(r'@RequestMapping\(\s*"([^"]+)"', code.split("class ", 1)[0])
        for match in re.finditer(r'(?m)^\s*@(Get|Post|Put|Delete|Patch)Mapping\(\s*(?:value\s*=\s*)?"([^"]+)"([^)]*)\)', code):
            verb, uri, options = match.groups()
            conditions = tuple(sorted(re.findall(
                r'\b(params|headers|consumes|produces)\s*=\s*("[^"]*"|\{[^}]*\}|[^,\s]+)', options)))
            routes[(verb, prefix[1] if prefix else "", uri, conditions)].append(file.name)
    for route, files in routes.items():
        if len(files) > 1:
            errors.append(f"{module} 重复映射 {route} {files}")
    if module.startswith("spring-ai-ollama-rag-"):
        if not any("RagConfiguration" in f.read_text() for f in source.rglob("*.java")):
            errors.append(f"{module} 未接入共享入库和检索接口")
if any(node.text == "true" for node in pom.findall(".//{*}plugin")
       if node.findtext("{*}artifactId") == "maven-surefire-plugin"
       for node in node.findall("./{*}configuration/*") if node.tag.split("}")[-1] in {"skip", "skipTests"}):
    errors.append("Surefire 跳过测试")
print(f"检查 {len(modules)} 个模块，共 {len(errors)} 个问题")
print("\n".join(errors))
sys.exit(bool(errors))
