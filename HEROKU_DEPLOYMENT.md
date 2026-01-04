# Heroku Git Deployment Checklist

## ✅ Files Ready for Deployment

Your application is now configured for Heroku deployment via Git. Here's what has been set up:

### 1. **pom.xml** ✅
- ✅ Production profile added with `vaadin-dev` exclusion
- ✅ `vaadin-maven-plugin` configured to run `build-frontend` goal in production
- ✅ Spring Boot packaging set to `jar`

### 2. **system.properties** ✅
- ✅ Java 21 runtime specified for Heroku

### 3. **Procfile** ✅
- ✅ Web dyno command configured to run the JAR file
- ✅ Port binding configured via `$PORT` environment variable

### 4. **settings.xml** ✅
- ✅ Maven settings to activate production profile automatically during Heroku build

### 5. **application.properties** ✅
- ✅ Port configuration reads from Heroku's `PORT` environment variable
- ✅ Development-only properties removed or commented out
- ✅ `spring.jpa.hibernate.ddl-auto` commented out (should not be used in production)

## 🚀 Deployment Commands

You've already initialized Git and added the Heroku remote. Now deploy:

```bash
# Make sure all new files are tracked
git add .

# Commit all changes
git commit -am "Configure for Heroku production deployment"

# Deploy to Heroku
git push heroku main
```

## 📋 What Happens During Deployment

When you push to Heroku:

1. **Heroku detects Maven project** (via `pom.xml`)
2. **Uses `settings.xml`** to activate the production profile
3. **Runs Maven build** with production optimizations:
   - Excludes `vaadin-dev` dependency
   - Runs `vaadin:build-frontend` to create optimized frontend bundle
   - Minifies and bundles JavaScript/TypeScript
   - Creates production-ready JAR file
4. **Starts web dyno** using the `Procfile` command
5. **Binds to Heroku's PORT** automatically

## ⚠️ Important Production Considerations

### Database Configuration
Your app currently uses H2 in-memory database. **This will NOT persist data between restarts!**

For production, you should:

1. **Add PostgreSQL addon:**
   ```bash
   heroku addons:create heroku-postgresql:essential-0 --app whoop-dashboard
   ```

2. **Add PostgreSQL dependency** to `pom.xml`:
   ```xml
   <dependency>
       <groupId>org.postgresql</groupId>
       <artifactId>postgresql</artifactId>
       <scope>runtime</scope>
   </dependency>
   ```

3. **Update application.properties** (or use environment-specific profiles):
   ```properties
   # Heroku sets DATABASE_URL automatically
   spring.datasource.url=${DATABASE_URL:jdbc:h2:mem:testdb}
   spring.datasource.username=${DB_USER:sa}
   spring.datasource.password=${DB_PASSWORD:}
   ```

4. **Use Flyway or Liquibase** for database migrations instead of `hibernate.ddl-auto=update`

### Security Considerations

Before going to production:
- [ ] Remove or secure any test/sample data endpoints
- [ ] Add proper authentication if handling sensitive data
- [ ] Configure HTTPS (Heroku provides this automatically)
- [ ] Set up proper CORS policies if needed
- [ ] Review and update security headers

### Monitoring

After deployment:
```bash
# View logs
heroku logs --tail --app whoop-dashboard

# Check dyno status
heroku ps --app whoop-dashboard

# Open the app
heroku open --app whoop-dashboard
```

## 🔧 Troubleshooting

### If deployment fails:

1. **Check build logs:**
   ```bash
   heroku logs --tail --app whoop-dashboard
   ```

2. **Verify production build locally:**
   ```bash
   ./mvnw clean package -Pproduction
   java -jar target/whoop-dashboard-1.0-SNAPSHOT.jar
   ```

3. **Common issues:**
   - Frontend build timeout → Increase Heroku build timeout
   - Memory issues → Upgrade dyno type
   - Database connection → Verify DATABASE_URL is set

### Force production mode explicitly

If the settings.xml doesn't work, you can set a Heroku config var:
```bash
heroku config:set MAVEN_CUSTOM_OPTS="-Pproduction" --app whoop-dashboard
```

## 📚 Resources

- [Heroku Java Support](https://devcenter.heroku.com/articles/java-support)
- [Heroku Maven Support](https://devcenter.heroku.com/articles/java-support#maven)
- [Vaadin Production Deployment](https://vaadin.com/docs/latest/flow/production)
- [Spring Boot on Heroku](https://devcenter.heroku.com/articles/deploying-spring-boot-apps-to-heroku)

## ✨ Your App is Ready!

Run the deployment commands above and your Whoop Dashboard will be live on Heroku! 🎉
