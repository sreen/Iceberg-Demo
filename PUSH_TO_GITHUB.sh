#!/bin/bash
# Script to push Iceberg Core Maintenance Demo to GitHub
# Usage: ./PUSH_TO_GITHUB.sh

set -e

echo "============================================"
echo "GitHub Push Script for Iceberg Demo"
echo "============================================"
echo ""

# Check if we're in the right directory
if [ ! -f "pom.xml" ]; then
    echo "Error: Not in project root directory"
    exit 1
fi

# Show current status
echo "Current repository status:"
git status --short
echo ""

# Check if remote exists
if git remote get-url origin > /dev/null 2>&1; then
    echo "Remote 'origin' already configured:"
    git remote -v
    echo ""
    read -p "Update remote URL? (y/n) " -n 1 -r
    echo ""
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        read -p "Enter GitHub username: " GITHUB_USER
        git remote set-url origin https://github.com/${GITHUB_USER}/iceberg-core-maint-demo.git
        echo "Remote updated!"
    fi
else
    echo "No remote configured. Adding remote..."
    read -p "Enter GitHub username: " GITHUB_USER
    git remote add origin https://github.com/${GITHUB_USER}/iceberg-core-maint-demo.git
    echo "Remote added!"
fi

echo ""
echo "Current remote:"
git remote -v
echo ""

# Ensure branch is 'main'
CURRENT_BRANCH=$(git branch --show-current)
if [ "$CURRENT_BRANCH" != "main" ]; then
    echo "Renaming branch from '$CURRENT_BRANCH' to 'main'..."
    git branch -M main
fi

echo ""
echo "============================================"
echo "Ready to push!"
echo "============================================"
echo ""
echo "IMPORTANT: You need a Personal Access Token"
echo "1. Create token: https://github.com/settings/tokens/new"
echo "2. Select 'repo' scope"
echo "3. Copy the token"
echo ""
read -p "Press Enter to push to GitHub (or Ctrl+C to cancel)..."

# Configure credential helper if not already configured
if ! git config --global credential.helper > /dev/null 2>&1; then
    echo ""
    read -p "Configure credential helper to store token? (y/n) " -n 1 -r
    echo ""
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        git config --global credential.helper osxkeychain
        echo "Credential helper configured!"
    fi
fi

echo ""
echo "Pushing to GitHub..."
echo "When prompted:"
echo "  Username: $(git remote get-url origin | sed -n 's/.*github.com[:/]\([^/]*\).*/\1/p')"
echo "  Password: <paste your Personal Access Token>"
echo ""

git push -u origin main

echo ""
echo "============================================"
echo "✅ Successfully pushed to GitHub!"
echo "============================================"
echo ""
echo "View your repository at:"
git remote get-url origin | sed 's/\.git$//' | sed 's/git@github.com:/https:\/\/github.com\//'

