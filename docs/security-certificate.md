⏺ To get HTTPS (remove "Not Secure"), you need to add CloudFront with an SSL certificate. S3 website endpoints only support HTTP.

Steps to Add HTTPS:

1. Request SSL Certificate (AWS Certificate Manager)

- Go to AWS Certificate Manager (ACM)
- Important: Must be in us-east-1 region (required for CloudFront)
- Click Request a certificate → Request a public certificate
- Add domain names:
    - example.com
    - www.example.com (if using www)
- Validation method: DNS validation (easier with Route 53)
- Click Request
- Click Create records in Route 53 (auto-adds validation records)
- Wait 5-30 minutes for certificate to be issued (status changes to "Issued")

2. Create CloudFront Distribution

- Go to CloudFront → Create distribution

Origin settings:
- Origin domain: Select your S3 bucket website endpoint (not the bucket itself)
    - Should look like: your-bucket.s3-website-us-east-1.amazonaws.com
    - Or manually enter the S3 website endpoint URL
- Protocol: HTTP only
- Origin path: Leave blank

Default cache behavior:
- Viewer protocol policy: Redirect HTTP to HTTPS
- Allowed HTTP methods: GET, HEAD
- Cache policy: CachingOptimized

Settings:
- Alternate domain names (CNAMEs): example.com, www.example.com
- Custom SSL certificate: Select your ACM certificate
- Default root object: index.html
- IPv6: Enable

Click Create distribution
- Wait 5-15 minutes for deployment (Status: "Enabled")
- Note the Distribution domain name (e.g., d1234567890.cloudfront.net)

3. Update Route 53 Records

- Go to Route 53 → Hosted zones → Your domain
- Edit your existing A record (or create new):
    - Record name: blank (root) or www
    - Record type: A
    - Alias: ON
    - Route traffic to: Alias to CloudFront distribution
    - Select your CloudFront distribution
    - Click Save

Repeat for both root and www if using both.

4. Test

- Wait 5-10 minutes for DNS propagation
- Visit https://your-domain.com
- Should now show a lock icon (secure)

5. Update S3 Deployment (Optional - More Secure)

Change bucket to private and only allow CloudFront access, but this requires:
- Disabling S3 website hosting
- Using S3 REST endpoint instead
- Setting up Origin Access Control (OAC)

For now, you can keep the current S3 setup - CloudFront will work fine caching the public S3 website.

Summary:

1. ACM certificate (in us-east-1)
2. CloudFront distribution pointing to S3 website endpoint
3. Route 53 pointing to CloudFront (instead of S3)

Cost impact: CloudFront has a free tier (50 GB/month), then ~$0.085/GB. For a small app, likely under $1/month.
