# 3、Spring AI 项目实践：基于 Spring AI 的小学生成长分析系统

## 一、项目概述

本项目实践展示了如何使用 Spring AI 实现小学生成长分析系统，通过分析学生的学习数据、行为数据和社交数据，为教师和家长提供全面的学生成长评估。

做成长分析时，我们先把成绩、行为记录和反馈整理成一段话，再请模型给出建议。可以先用 [spring-ai-ollama-prompt](../../spring-ai-ollama-prompt/)
中的 [PromptController](../../spring-ai-ollama-prompt/src/main/java/io/github/partmeai/ollama/controller/PromptController.java)
试试这一步。上一篇的 [EvaluationAssistantController](../../spring-ai-ollama-prompt/src/main/java/io/github/partmeai/ollama/controller/EvaluationAssistantController.java)
可以根据同一份材料生成寄语。

本篇接着用 JPA 保存记录，用 Vue 和 Chart.js 展示成绩变化。下面的 `spring-ai-student-analysis`
是独立练习，仓库中没有这个子模块。只想先看提示词的效果，可以直接看第六节。

### 1.1 代码地址

**GitHub**：https://github.com/partme-ai/spring-ai-examples/tree/main/spring-ai-ollama-prompt

**本地路径**：[`spring-ai-ollama-prompt/`](../../spring-ai-ollama-prompt/)

### 1.2 核心功能

- **成长记录整理**：把成绩、课堂表现和家长反馈整理成提示词
- **成长建议**：调用 Ollama 生成学生的学习和成长建议
- **成绩趋势展示（扩展示例）**：用图表展示多次考试的成绩变化

## 二、技术栈

| 技术栈                      | 版本  | 说明                           |
|-----------------------------|-------|--------------------------------|
| Java                        | 17+   | 编程语言                       |
| Spring Boot                 | 4.2.0 | 应用框架                       |
| Spring AI                   | 2.1.0 | AI 集成框架                    |
| Ollama                      | -     | 本地运行大语言模型             |
| Spring Data JPA、PostgreSQL | -     | 独立练习中保存学生和成长记录   |
| Vue、Axios                  | Vue 3 | 独立练习中的页面展示和接口调用 |
| Chart.js                    | -     | 绘制成绩趋势图                 |

## 三、核心架构

### 3.1 核心功能

1. **学习成绩分析**：分析学生的考试成绩，生成学习趋势图表
2. **行为习惯分析**：分析学生的课堂表现、作业完成情况等
3. **社交能力分析**：分析学生的社交互动情况
4. **个性化建议**：基于 AI 分析生成个性化的学习和成长建议
5. **教师/家长反馈**：收集和分析教师与家长的反馈

### 3.2 系统架构

```
小学生成长分析系统/
├── 前端：Vue 3 + Chart.js
├── 后端：Spring Boot + Spring AI
├── 数据存储：PostgreSQL
└── AI 模型：Ollama（通过 OLLAMA_CHAT_MODEL 指定）
```

## 四、实现步骤

### 4.1 添加依赖

项目使用 `spring-ai-starter-model-ollama` 和 `spring-boot-starter-webmvc`。搭建独立示例时，以 Spring Boot 4.2.0 为父工程，在
`pom.xml` 中加入下面的依赖。

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-model-ollama</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>2.1.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

### 4.2 配置文件

下面是独立示例的 `application.properties`。请使用专门的本地练习库，`ddl-auto=update` 会修改表结构。数据库账号和应用登录账号分别用环境变量配置。

```properties
# 数据库配置
spring.datasource.url=jdbc:postgresql://localhost:5432/student_analysis
spring.datasource.username=${STUDENT_DB_USER}
spring.datasource.password=${STUDENT_DB_PASSWORD}

# JPA 配置
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Ollama 配置
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.init.pull-model-strategy=${OLLAMA_PULL_STRATEGY:never}
spring.ai.ollama.chat.options.model=${OLLAMA_CHAT_MODEL:qwen3:0.6b}

# 安全配置
spring.security.user.name=${STUDENT_APP_USER}
spring.security.user.password=${STUDENT_APP_PASSWORD}
```

### 4.3 数据模型

创建学生、成绩、行为记录等数据模型。每个实体单独保存一个 Java 文件。这里把公共的包名和导入放在一起，使用 Lombok 生成 getter 和
setter。编译时需要开启注解处理。

```java
package io.github.partmeai.student.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.util.ArrayList;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Entity
public class Student {
    @Id
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Integer age;
    private String grade;
    private String classNumber;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    private List<Score> scores = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    private List<BehaviorRecord> behaviorRecords = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    private List<Feedback> feedbacks = new ArrayList<>();
}

@Getter
@Setter
@Entity
public class Score {
    @Id
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String subject;
    private Integer score;
    private LocalDate testDate;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;
}

@Getter
@Setter
@Entity
public class BehaviorRecord {
    @Id
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String behaviorType;
    private String description;
    private LocalDate recordDate;
    private Integer score; // 行为评分

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;
}

@Getter
@Setter
@Entity
public class Feedback {
    @Id
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String type; // teacher, parent
    private String content;
    private LocalDate feedbackDate;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "student_id")
    private Student student;
}
```

### 4.4 AI 分析服务

项目中 `GET /v1/prompt` 通过 `PromptTemplate` 把请求参数填入模板，再调用 `OllamaChatModel`。

```java
PromptTemplate promptTemplate = new PromptTemplate("{message}");
Prompt prompt = promptTemplate.create(Map.of("message", message));
return chatModel.call(prompt).getResults();
```

在成长分析系统里，我们还要把三类数据拼到一起。下面自己写一个 `AIAnalysisService`，把分析要求放在系统消息中，具体记录放在用户消息中，最后用
`ChatClient` 取出回答正文。

```java
package io.github.partmeai.student.service;

import io.github.partmeai.student.model.Student;
import io.github.partmeai.student.model.Score;
import io.github.partmeai.student.model.BehaviorRecord;
import io.github.partmeai.student.model.Feedback;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AIAnalysisService {

    private final ChatClient chatClient;

    public AIAnalysisService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String analyzeStudentGrowth(Student student) {
        // 构建分析提示
        StringBuilder promptContent = new StringBuilder();
        promptContent.append("请分析以下学生的成长情况：\n");
        promptContent.append("学生姓名：").append(student.getName()).append("\n");
        promptContent.append("年级：").append(student.getGrade()).append("\n");
        promptContent.append("班级：").append(student.getClassNumber()).append("\n");

        // 添加成绩信息
        promptContent.append("\n成绩情况：\n");
        for (Score score : student.getScores()) {
            promptContent.append(score.getSubject()).append(": ").append(score.getScore())
                    .append(" (").append(score.getTestDate()).append(")\n");
        }

        // 添加行为记录
        promptContent.append("\n行为记录：\n");
        for (BehaviorRecord record : student.getBehaviorRecords()) {
            promptContent.append(record.getBehaviorType()).append(": ").append(record.getDescription())
                    .append(" 评分:").append(record.getScore()).append("\n");
        }

        // 添加反馈信息
        promptContent.append("\n反馈信息：\n");
        for (Feedback feedback : student.getFeedbacks()) {
            promptContent.append(feedback.getType()).append(": ").append(feedback.getContent()).append("\n");
        }

        // 构建提示
        Prompt prompt = new Prompt(List.of(
            new SystemMessage("你是一个专业的教育分析师，擅长分析学生的成长情况并提供有针对性的建议。"),
            new UserMessage(promptContent.toString() + "\n请提供详细的成长分析和个性化建议。")
        ));

        // 调用 AI 模型
        return chatClient.prompt(prompt).call().content();
    }

}
```

### 4.5 控制器

录入学生时，成绩、行为记录和反馈都要关联到当前学生，这样重新查询时才能读到这些数据。返回 JSON 时，用 `@JsonIgnore` 跳过子记录里的
`student`，避免循环引用。`/csrf` 供第六节的表单保护实验使用。

控制器和下面的 Repository 接口按第 5.1 节的目录分别保存。

```java
package io.github.partmeai.student.controller;

import io.github.partmeai.student.model.Student;
import io.github.partmeai.student.repository.StudentRepository;
import io.github.partmeai.student.service.AIAnalysisService;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.web.csrf.CsrfToken;
import java.util.Map;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AIAnalysisService aiAnalysisService;

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("headerName", token.getHeaderName(), "token", token.getToken());
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @GetMapping("/{id}")
    public Student getStudentById(@PathVariable Long id) {
        return studentRepository.findById(id).orElseThrow();
    }

    @PostMapping
    public Student createStudent(@RequestBody Student student) {
        student.getScores().forEach(score -> score.setStudent(student));
        student.getBehaviorRecords().forEach(record -> record.setStudent(student));
        student.getFeedbacks().forEach(feedback -> feedback.setStudent(student));
        return studentRepository.save(student);
    }

    @GetMapping("/{id}/analysis")
    public String getStudentAnalysis(@PathVariable Long id) {
        Student student = studentRepository.findById(id).orElseThrow();
        return aiAnalysisService.analyzeStudentGrowth(student);
    }

}
```

```java
package io.github.partmeai.student.repository;

import io.github.partmeai.student.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
}
```

## 五、完整示例

### 5.1 项目结构

把上面的代码放到一起，独立示例的目录如下。

```
spring-ai-student-analysis/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/
│   │   │       └── github/
│   │   │           └── partmeai/
│   │   │               └── student/
│   │   │                   ├── model/
│   │   │                   │   ├── Student.java
│   │   │                   │   ├── Score.java
│   │   │                   │   ├── BehaviorRecord.java
│   │   │                   │   └── Feedback.java
│   │   │                   ├── repository/
│   │   │                   │   └── StudentRepository.java
│   │   │                   ├── service/
│   │   │                   │   └── AIAnalysisService.java
│   │   │                   ├── controller/
│   │   │                   │   └── StudentController.java
│   │   │                   └── SpringAiStudentAnalysisApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
│           └── io/
│               └── github/
│                   └── partmeai/
│                       └── student/
│                           └── SpringAiStudentAnalysisApplicationTests.java
├── pom.xml
├── .gitignore
├── README.md
├── mvnw
└── mvnw.cmd
```

### 5.2 主应用类

```java
package io.github.partmeai.student;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringAiStudentAnalysisApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiStudentAnalysisApplication.class, args);
    }

}
```

### 5.3 前端实现

#### 5.3.1 技术栈

- Vue 3
- Chart.js
- Axios

#### 5.3.2 核心组件

1. **学生列表组件**：展示所有学生信息
2. **学生详情组件**：展示学生详细信息
3. **成绩分析组件**：使用 Chart.js 展示成绩趋势
4. **行为分析组件**：展示行为记录和评分
5. **AI 分析组件**：展示 AI 生成的分析报告

#### 5.3.3 示例代码

把下面的组件放到 Vue 3 工程中，安装 Axios 和 Chart.js。这里使用相对路径，页面和后端放在同一站点，或者给开发服务器配置 `/api`
代理。先登录再访问页面。选择学生后，等 Vue 显示画布再绘图。

```vue
<template>
  <div class="student-analysis">
    <h1>学生成长分析系统</h1>

    <div class="student-list">
      <h2>学生列表</h2>
      <ul>
        <li v-for="student in students" :key="student.id"
            @click="selectStudent(student)">
          {{ student.name }} - {{ student.grade }}{{ student.classNumber }}
        </li>
      </ul>
    </div>

    <div v-if="selectedStudent" class="student-detail">
      <h2>{{ selectedStudent.name }} 成长分析</h2>

      <div class="score-analysis">
        <h3>成绩分析</h3>
        <canvas ref="scoreChart"></canvas>
      </div>

      <div class="behavior-analysis">
        <h3>行为分析</h3>
        <ul>
          <li v-for="record in selectedStudent.behaviorRecords" :key="record.id">
            {{ record.behaviorType }}: {{ record.description }} (评分: {{ record.score }})
          </li>
        </ul>
      </div>

      <div class="ai-analysis">
        <h3>AI 分析报告</h3>
        <div v-if="analysisResult" class="analysis-content">
          {{ analysisResult }}
        </div>
        <button @click="getAnalysis" v-else>获取分析报告</button>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import Chart from 'chart.js/auto';
import { markRaw } from 'vue';

export default {
  data() {
    return {
      students: [],
      selectedStudent: null,
      analysisResult: null,
      scoreChart: null
    };
  },
  mounted() {
    this.loadStudents();
  },
  beforeUnmount() {
    this.scoreChart?.destroy();
  },
  methods: {
    async loadStudents() {
      const response = await axios.get('/api/students');
      this.students = response.data;
    },
    async selectStudent(student) {
      this.selectedStudent = student;
      this.analysisResult = null;
      await this.$nextTick();
      this.renderScoreChart();
    },
    async getAnalysis() {
      const id = this.selectedStudent.id;
      const response = await axios.get(`/api/students/${id}/analysis`);
      if (this.selectedStudent.id === id) {
        this.analysisResult = response.data;
      }
    },
    renderScoreChart() {
      if (this.scoreChart) {
        this.scoreChart.destroy();
      }

      const ctx = this.$refs.scoreChart.getContext('2d');
      const scores = this.selectedStudent.scores ?? [];
      const dates = [...new Set(scores.map(s => s.testDate))].sort();

      const subjects = [...new Set(scores.map(s => s.subject))];
      const datasets = subjects.map(subject => {
        const subjectScores = scores.filter(s => s.subject === subject);
        return {
          label: subject,
          data: dates.map(date => subjectScores.find(s => s.testDate === date)?.score ?? null),
          borderColor: this.getRandomColor(),
          tension: 0.1
        };
      });

      this.scoreChart = markRaw(new Chart(ctx, {
        type: 'line',
        data: {
          labels: dates,
          datasets: datasets
        },
        options: {
          responsive: true,
          plugins: {
            legend: {
              position: 'top',
            },
            title: {
              display: true,
              text: '成绩趋势'
            }
          }
        }
      }));
    },
    getRandomColor() {
      const letters = '0123456789ABCDEF';
      let color = '#';
      for (let i = 0; i < 6; i++) {
        color += letters[Math.floor(Math.random() * 16)];
      }
      return color;
    }
  }
};
</script>

<style scoped>
.student-analysis {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.student-list {
  margin-bottom: 30px;
}

.student-list ul {
  list-style: none;
  padding: 0;
}

.student-list li {
  padding: 10px;
  border: 1px solid #ddd;
  margin-bottom: 5px;
  cursor: pointer;
}

.student-list li:hover {
  background-color: #f5f5f5;
}

.student-detail {
  border: 1px solid #ddd;
  padding: 20px;
  border-radius: 5px;
}

.score-analysis {
  margin-bottom: 30px;
}

.behavior-analysis {
  margin-bottom: 30px;
}

.ai-analysis {
  margin-bottom: 30px;
}

.analysis-content {
  white-space: pre-line;
  border: 1px solid #ddd;
  padding: 15px;
  border-radius: 5px;
  background-color: #f9f9f9;
}
</style>
```

## 六、测试方法

请用虚构的学生资料做实验，避免把真实姓名、成绩或家庭信息带入请求地址。先测试仓库里的 `spring-ai-ollama-prompt`。启动
Ollama，执行 `ollama list` 看一下本机有哪些模型。下面以 `qwen3:0.6b` 为例，请按实际模型名修改。在仓库根目录执行以下命令。

```bash
export OLLAMA_CHAT_MODEL=qwen3:0.6b
mvn -B -ntp -pl spring-ai-ollama-prompt -am package
java -jar spring-ai-ollama-prompt/target/spring-ai-ollama-prompt-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1
```

打包时会运行两个使用真实模型生成寄语的测试。另开一个终端，先用一组虚构的数据试试分析效果，再对照教师寄语的口吻。

```bash
records='四年级，语文两次成绩为 85、88，数学为 90、92，英语为 88、90。课堂讨论积极，作业按时完成。'
curl -fsSG http://localhost:8080/v1/prompt --data-urlencode "message=${records}请比较两次成绩，并给出一条学习建议。"
curl -fsSG http://localhost:8080/evaluation/getWordsOfWishByTeacher --data-urlencode "message=${records}请生成一段期末教师寄语。"
```

两个接口都返回生成结果数组，从第一项的 `output.text` 读回答。检查三门课的分数变化是否和输入一致，建议有没有依据。这一步还没有保存学生记录。

下面再验证独立的成长分析系统。请先停止占用 8080 端口的示例应用。

1. **启动 PostgreSQL**，准备独立的练习库。
2. **启动 Ollama**，确认所选模型可用。
3. **启动应用**，设置第 4.2 节的环境变量后，运行 `SpringAiStudentAnalysisApplication` 类。
4. **添加测试数据**。示例启用了 Spring Security，先取得 CSRF 令牌，提交时带上同一会话的 Cookie。以下命令需要 Python
   3，在同一终端执行，按提示输入练习账号的密码。
   ```bash
   session=$(mktemp)
   token=$(curl -fsS --user "$STUDENT_APP_USER" -c "$session" \
     http://localhost:8080/api/students/csrf)
   printf '%s' "$token" | python3 -c 'import json,sys; d=json.load(sys.stdin); print(d["headerName"] + ": " + d["token"])' | \
   curl -fsS --user "$STUDENT_APP_USER" -b "$session" -H @- -X POST http://localhost:8080/api/students \
     -H "Content-Type: application/json" \
     -d '{
       "name": "张三",
       "age": 10,
       "grade": "四年级",
       "classNumber": "三班",
       "scores": [
         {"subject": "语文", "score": 85, "testDate": "2024-01-15"},
         {"subject": "数学", "score": 90, "testDate": "2024-01-15"},
         {"subject": "英语", "score": 88, "testDate": "2024-01-15"},
         {"subject": "语文", "score": 88, "testDate": "2024-03-15"},
         {"subject": "数学", "score": 92, "testDate": "2024-03-15"},
         {"subject": "英语", "score": 90, "testDate": "2024-03-15"}
       ],
       "behaviorRecords": [
         {"behaviorType": "课堂表现", "description": "积极参与课堂讨论", "score": 5, "recordDate": "2024-01-20"},
         {"behaviorType": "作业完成", "description": "按时完成作业", "score": 4, "recordDate": "2024-01-25"},
         {"behaviorType": "同学关系", "description": "与同学相处融洽", "score": 5, "recordDate": "2024-02-01"}
       ],
       "feedbacks": [
         {"type": "teacher", "content": "学习态度认真，成绩稳步提升", "feedbackDate": "2024-03-01"},
         {"type": "parent", "content": "在家表现良好，主动完成作业", "feedbackDate": "2024-03-05"}
       ]
     }'
   rm -f "$session"
   ```
5. **获取分析报告**，把下面的 `1` 改为创建学生时实际返回的 `id`。先确认第二次查询仍能拿到 6 条成绩、3 条行为记录和 2
   条反馈，再检查分析结果。
   ```bash
   student_id=1
   curl -fsS --user "$STUDENT_APP_USER" "http://localhost:8080/api/students/$student_id"
   curl -fsS --user "$STUDENT_APP_USER" "http://localhost:8080/api/students/$student_id/analysis"
   ```

6. **查看图表**，打开前端，选择刚才添加的学生。横轴应按 1 月、3 月排列，语文从 85 到 88，数学从 90 到 92，英语从 88 到
   90。再点击“获取分析报告”，确认页面展示的是当前学生的分析结果。

## 七、最佳实践

1. **数据安全**：确保学生数据的安全性和隐私保护
2. **模型选择**：选择适合教育场景的 AI 模型
3. **数据质量**：确保输入数据的准确性和完整性
4. **分析结果解释**：为教师和家长提供易于理解的分析结果
5. **持续改进**：根据反馈不断优化分析算法和模型

## 八、相关资源

- [Spring AI 官方文档](https://spring.io/projects/spring-ai)
- [Ollama 官方文档](https://ollama.com/docs)
- [Chart.js 官方文档](https://www.chartjs.org/docs/latest/)
- [Vue 3 官方文档](https://vuejs.org/)

## 九、扩展场景

1. **多维度分析**：增加更多维度的分析，如兴趣爱好、特长等
2. **预测模型**：基于历史数据预测学生未来的成长趋势
3. **个性化学习计划**：根据分析结果生成个性化的学习计划
4. **家校互动**：提供教师和家长的互动平台
5. **数据导出**：支持分析报告的导出功能
