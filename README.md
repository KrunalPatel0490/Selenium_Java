# Selenium Test Automation Framework

This is a robust test automation framework built with Selenium WebDriver, Java, Maven, TestNG, and Extent Reports.

## Prerequisites

- Java JDK 11 or higher
- Maven 3.6.0 or higher
- Chrome browser (or any other browser you want to test with)
- Internet connection (for downloading dependencies)

## Framework Structure

```
src/main/java/
├── com/automation/
│   ├── base/           # Base classes and configurations
│   ├── pages/          # Page Object Model classes
│   ├── utils/          # Utility classes
│   └── listeners/      # TestNG listeners
└── resources/          # Configuration files, test data

src/test/java/
└── com/automation/tests/  # Test classes
```

## Setup Instructions

1. Clone the repository
2. Navigate to the project directory
3. Run `mvn clean install` to download all dependencies

## Running Tests

To run all tests:
```bash
mvn clean test
```

To run a specific test class:
```bash
mvn test -Dtest=LoginTest
```

To run tests with a specific browser:
```bash
mvn test -Dbrowser=chrome
```

## Viewing Reports

After test execution, you can find the Extent Reports in the `test-output/ExtentReport.html` file. Open this file in any web browser to view the test execution report.

## Adding New Tests

1. Create a new test class in `src/test/java/com/automation/tests/`
2. Extend `BaseTest` class
3. Create page objects in `src/main/java/com/automation/pages/`
4. Add test methods with `@Test` annotation

## Best Practices

- Follow Page Object Model (POM) design pattern
- Use meaningful test method names
- Add proper assertions
- Handle test data externally
- Use explicit waits instead of Thread.sleep()
- Keep tests independent of each other
