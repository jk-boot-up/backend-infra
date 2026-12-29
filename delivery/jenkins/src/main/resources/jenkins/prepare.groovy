// Runs once when Jenkins starts: two hands to work with, and one secret. The code is for this local lab only.
import com.cloudbees.plugins.credentials.CredentialsScope
import com.cloudbees.plugins.credentials.SystemCredentialsProvider
import hudson.util.Secret
import jenkins.model.Jenkins
import org.jenkinsci.plugins.plaincredentials.impl.StringCredentialsImpl

Jenkins.get().numExecutors = 2
def secrets = SystemCredentialsProvider.instance
secrets.credentials.add(new StringCredentialsImpl(CredentialsScope.GLOBAL, 'garage-code',
        'Opens the garage with the delivery bicycles', Secret.fromString('lab-4711')))
secrets.save()
