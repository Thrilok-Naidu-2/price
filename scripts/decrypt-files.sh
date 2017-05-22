if [[ -n "$GPG_PRIVATE_KEY" ]]; then
    echo "$GPG_PRIVATE_KEY" >> ~/gpg-private-key.pem
    gpg --allow-secret-key-import --import ~/gpg-private-key.pem
    blackbox_decrypt_all_files
fi
killall gpg-agent
cp -r . ../git-repo-prepared