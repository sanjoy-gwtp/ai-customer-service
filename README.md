# AI Customer Service

An intelligent customer service application that integrates with Gmail, Shopify, Airtable, and Webshipper to automatically generate and manage customer email responses using OpenAI.

## Features

- **Email Integration**: Automatically fetches unread emails from Gmail
- **AI-Powered Responses**: Generates professional customer service responses using OpenAI GPT-4
- **Multi-Platform Integration**:
  - Gmail API for email management
  - Shopify API for customer and order data
  - Airtable API for CRM integration
  - Webshipper API for shipping information
  - OpenAI API for AI response generation
- **Human-in-the-Loop**: Review queue for approving AI-generated responses before sending
- **Action Suggestions**: AI suggests actions like refunds, tracking updates, etc.
- **Modern UI**: HTMX + Thymeleaf with Web Awesome design tokens

## Tech Stack

- **Backend**: Spring Boot 3.2.1, Kotlin 1.9.21
- **Database**: PostgreSQL with Flyway migrations
- **Frontend**: HTMX, Thymeleaf, Web Awesome components
- **Build**: Gradle (Kotlin DSL)
- **Database Access**: Spring JdbcClient
- **Scheduled Jobs**: @Scheduled annotation

## Prerequisites

- Java 17 or higher
- PostgreSQL 14+
- Gmail API credentials
- Shopify store credentials
- Airtable API key
- Webshipper API key
- OpenAI API key

## Setup Instructions

### 1. Database Setup

Start PostgreSQL using Docker Compose:

```bash
docker-compose up -d
```

Or install PostgreSQL and create a database:

```sql
CREATE DATABASE ai_customer_service;
```

### 2. Gmail API Setup

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project
3. Enable Gmail API
4. Create OAuth 2.0 credentials (Desktop app)
5. Download credentials and save as `credentials/gmail-credentials.json`
6. On first run, you'll be prompted to authorize the application

### 3. API Keys Configuration

Create `application-local.yml` in `src/main/resources/`:

```yaml
api:
  gmail:
    credentials-path: credentials/gmail-credentials.json
    token-path: credentials/gmail-token.json

  shopify:
    shop-url: https://your-store.myshopify.com
    api-key: your-shopify-api-key
    api-secret: your-shopify-api-secret
    access-token: your-shopify-access-token

  airtable:
    api-key: your-airtable-api-key
    base-id: your-airtable-base-id

  webshipper:
    api-url: https://api.webshipper.io/v2
    api-key: your-webshipper-api-key

  openai:
    api-key: your-openai-api-key
    model: gpt-4-turbo-preview
```

Or use environment variables:

```bash
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export GMAIL_CREDENTIALS_PATH=credentials/gmail-credentials.json
export GMAIL_TOKEN_PATH=credentials/gmail-token.json
export SHOPIFY_SHOP_URL=https://your-store.myshopify.com
export SHOPIFY_API_KEY=your-key
export SHOPIFY_API_SECRET=your-secret
export SHOPIFY_ACCESS_TOKEN=your-token
export AIRTABLE_API_KEY=your-key
export AIRTABLE_BASE_ID=your-base-id
export WEBSHIPPER_API_KEY=your-key
export OPENAI_API_KEY=your-key
```

### 4. Build and Run

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun
```

The application will be available at `http://localhost:8080`

## Usage

1. **Automatic Email Processing**:
   - The application checks for new emails every minute (configurable)
   - New emails are automatically analyzed by AI
   - Responses and actions are generated and added to the review queue

2. **Review Queue**:
   - Navigate to `http://localhost:8080/review`
   - View all emails pending review
   - Click "Review" to see details

3. **Review Email**:
   - View original email and AI-generated response
   - Edit the response if needed
   - Approve and send, or reject

4. **Actions**:
   - Review suggested actions (refunds, tracking updates, etc.)
   - Approve actions for execution

## Project Structure

```
src/
├── main/
│   ├── kotlin/com/aiservice/
│   │   ├── Application.kt
│   │   ├── client/               # API clients
│   │   │   ├── GmailClient.kt
│   │   │   ├── OpenAiClient.kt
│   │   │   ├── ShopifyClient.kt
│   │   │   ├── AirtableClient.kt
│   │   │   └── WebshipperClient.kt
│   │   ├── config/               # Configuration classes
│   │   │   └── ApiConfig.kt
│   │   ├── controller/           # Web controllers
│   │   │   ├── HomeController.kt
│   │   │   └── ReviewController.kt
│   │   ├── domain/               # Domain models
│   │   │   ├── Customer.kt
│   │   │   ├── Email.kt
│   │   │   ├── EmailResponse.kt
│   │   │   ├── EmailAction.kt
│   │   │   └── ReviewQueueItem.kt
│   │   ├── repository/           # Data access layer
│   │   │   ├── CustomerRepository.kt
│   │   │   ├── EmailRepository.kt
│   │   │   ├── EmailResponseRepository.kt
│   │   │   ├── EmailActionRepository.kt
│   │   │   └── ReviewQueueRepository.kt
│   │   └── service/              # Business logic
│   │       ├── EmailProcessingService.kt
│   │       ├── EmailScheduler.kt
│   │       └── ReviewService.kt
│   └── resources/
│       ├── application.yml
│       ├── db/migration/         # Flyway migrations
│       │   └── V1__Initial_schema.sql
│       └── templates/            # Thymeleaf templates
│           ├── layout.html
│           ├── review-queue.html
│           └── review-detail.html
```

## Database Schema

- **customers**: Customer information from Shopify/Airtable
- **emails**: Incoming customer emails
- **email_responses**: AI-generated responses
- **email_actions**: Suggested actions (refunds, updates, etc.)
- **review_queue**: Emails awaiting human review
- **api_logs**: API call logs for monitoring

## Configuration

### Email Check Interval

Change how often the system checks for new emails (in milliseconds):

```yaml
email:
  check-interval: 60000  # 1 minute
  batch-size: 10
```

### OpenAI Model

Use a different OpenAI model:

```yaml
api:
  openai:
    model: gpt-4-turbo-preview  # or gpt-3.5-turbo for faster/cheaper responses
```

## Development

### Running Tests

```bash
./gradlew test
```

### Building for Production

```bash
./gradlew clean build
java -jar build/libs/ai-customer-service-0.0.1-SNAPSHOT.jar
```

## Troubleshooting

### Gmail Authentication Issues

- Ensure OAuth credentials are correct
- Delete `credentials/gmail-token.json` and re-authenticate
- Check that Gmail API is enabled in Google Cloud Console

### Database Connection Issues

- Verify PostgreSQL is running
- Check database credentials in `application.yml`
- Ensure database `ai_customer_service` exists

### API Integration Issues

- Verify all API keys are correct
- Check API logs in the database for error messages
- Ensure network access to all APIs

## License

MIT License

## Contributing

Pull requests are welcome. For major changes, please open an issue first to discuss what you would like to change.
