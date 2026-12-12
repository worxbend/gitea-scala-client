pipeline {
  agent any

  options {
    buildDiscarder(
      logRotator(
        artifactDaysToKeepStr: '7',
        artifactNumToKeepStr: '10',
        daysToKeepStr: '14',
        numToKeepStr: '20'
      )
    )
    timeout(time: 45, unit: 'MINUTES')
    timestamps()
  }

  stages {
    stage('Verify Build Configuration') {
      steps {
        sh '''
          test -x ./mill
          grep -Fq 'val scala = "3.8.4"' build.mill
          java -version
          ./mill --version
        '''
      }
    }

    stage('Publishing Guard Tests') {
      steps {
        sh "python3 -m unittest discover -s .github/scripts -p 'test_*.py'"
      }
    }

    stage('Generated Code Drift Check') {
      steps {
        sh '''
          python3 -c "import yaml; assert yaml.__version__ == '6.0.3'" 2>/dev/null || python3 -m pip install --user --break-system-packages --disable-pip-version-check PyYAML==6.0.3
          python3 -m unittest discover -s tools -p 'test_*.py'
          python3 -O tools/generate_contract.py
          git diff --exit-code -- core client docs
          test -z "$(git status --porcelain -- core client docs)"
        '''
      }
    }

    stage('Compile') {
      steps {
        sh './mill __.compile'
      }
    }

    stage('Unit Tests') {
      steps {
        sh './mill __.test'
      }
    }

    stage('Examples') {
      steps {
        sh './mill examples.run'
      }
    }

    stage('Public API Snapshot Check') {
      steps {
        sh './mill compatibility.check'
      }
    }

    stage('Publishable Artifacts') {
      steps {
        sh './mill __.docJar __.sourceJar __.publishArtifacts'
      }
    }
  }
}
