# GitHub Authentication Setup

## Error Explanation

GitHub no longer supports password authentication for Git operations. You need to use one of these methods:

## Solution 1: Personal Access Token (PAT) - Recommended

### Step 1: Create a Personal Access Token

1. Go to: https://github.com/settings/tokens
2. Click "Generate new token" → "Generate new token (classic)"
3. Give it a name: "Iceberg Demo Repo"
4. Select scopes:
   - ✅ `repo` (Full control of private repositories)
5. Click "Generate token"
6. **Copy the token immediately** (you won't see it again!)

### Step 2: Use Token for Authentication

**Option A: Use token in URL (one-time)**
```bash
git remote set-url origin https://YOUR_TOKEN@github.com/sreen/iceberg-core-maint-demo.git
git push -u origin main
```

**Option B: Use token as password (recommended)**
```bash
# When prompted for password, paste your token
git push -u origin main
# Username: sreen
# Password: <paste your token here>
```

**Option C: Store token in credential helper**
```bash
# macOS Keychain
git config --global credential.helper osxkeychain

# Then push (will prompt once, then stores in keychain)
git push -u origin main
```

## Solution 2: SSH Authentication

### Step 1: Check for existing SSH key
```bash
ls -la ~/.ssh/id_*.pub
```

### Step 2: Generate SSH key (if needed)
```bash
ssh-keygen -t ed25519 -C "your_email@example.com"
# Press Enter to accept default location
# Enter passphrase (optional but recommended)
```

### Step 3: Add SSH key to GitHub
```bash
# Copy your public key
cat ~/.ssh/id_ed25519.pub
# Copy the output

# Then:
# 1. Go to: https://github.com/settings/keys
# 2. Click "New SSH key"
# 3. Paste your public key
# 4. Click "Add SSH key"
```

### Step 4: Change remote to SSH
```bash
git remote set-url origin git@github.com:sreen/iceberg-core-maint-demo.git
git push -u origin main
```

## Solution 3: GitHub CLI (gh)

### Install GitHub CLI (if not installed)
```bash
# macOS
brew install gh

# Then authenticate
gh auth login
```

### Push using GitHub CLI
```bash
gh repo create iceberg-core-maint-demo --private --source=. --remote=origin --push
```

## Quick Fix (Easiest)

**Use Personal Access Token as password:**

1. Create token: https://github.com/settings/tokens/new
2. Select `repo` scope
3. Copy the token
4. Run:
   ```bash
   git push -u origin main
   ```
5. When prompted:
   - Username: `sreen`
   - Password: `<paste your token>` (NOT your GitHub password!)

## Verify Authentication

```bash
# Test SSH (if using SSH)
ssh -T git@github.com

# Test HTTPS (if using token)
git ls-remote origin
```

## Troubleshooting

### If token doesn't work:
- Make sure token has `repo` scope
- Check token hasn't expired
- Try creating a new token

### If SSH doesn't work:
- Test connection: `ssh -T git@github.com`
- Check SSH key is added to GitHub
- Verify remote URL uses `git@github.com:` not `https://`

