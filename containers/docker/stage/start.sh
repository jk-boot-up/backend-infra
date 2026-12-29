# Plays until Docker asks politely to stop, then says goodbye.
trap 'echo "the curtain falls"; exit 0' TERM
httpd -f -p 8080 -h /www &
wait
