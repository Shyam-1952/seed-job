pipelineJob("Ai-Rest-Api") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='5a915dcf-4601-4479-a20d-2ce32f81208c'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='marketbasket'
        RESOURCE_GROUP='marketbasket'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/AI-Rest-Api.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'hti_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  marketbasket.azurecr.io/falcon-ai-rest-api:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'Mb-dev-cluster',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' deploy.yaml"
                sh ('kubectl apply -f deploy.yaml -n falcon-dev')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("chatboat") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='5a915dcf-4601-4479-a20d-2ce32f81208c'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='marketbasket'
        RESOURCE_GROUP='marketbasket'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'copy', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/falcon-chat-poc.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'hti_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  marketbasket.azurecr.io/market-basket-chat-bot:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file chatbot_backend/Dockerfile chatbot_backend'
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'hti_dev_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' chatbot_backend/Kubernetes/deploy.yaml"
                sh ('kubectl apply -f chatbot_backend/Kubernetes/deploy.yaml -n falcon-dev')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("AI-Rest-API") {
	keepDependencies(false)
	disabled(false)
}

pipelineJob("Data-Extract-App") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='5a915dcf-4601-4479-a20d-2ce32f81208c'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='marketbasket'
        RESOURCE_GROUP='marketbasket'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'pre-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/falcon-chat-poc.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'hti_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  marketbasket.azurecr.io/market-basket-data-extract:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file chatbot_backend/Dockerfile chatbot_backend'
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'hti_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' chatbot_backend/Kubernetes/deploy.yaml"
                sh ('kubectl apply -f chatbot_backend/Kubernetes/deploy.yaml -n falcon-dev')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("monarc-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconmonarch'
        RESOURCE_GROUP='monarch-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'docker', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'monarc-acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconmonarch.azurecr.io/monarch-service:futuristic-1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'monarc-prod-aks',serverUrl: '') {
                sh "sed -i 's/BUILD/futuristic-1\$BUILD_NUMBER/g' kuberneties/falcon-axiom-service.yaml"
             sh ('kubectl apply -f kuberneties/falcon-axiom-service.yaml -n monarch')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("monarc-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconmonarch'
        RESOURCE_GROUP='monarch-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'docker', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'monarc-acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  falconmonarch.azurecr.io/monarch-ui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'monarc-prod-aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-axiom-ui.yaml"
             sh ('kubectl apply -f kuberneties/falcon-axiom-ui.yaml -n monarch')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='9b47ca1b-1814-4817-9dc9-c02f970d9553'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='edgeclaimsprodacr'
        RESOURCE_GROUP='Edge-Claims-Prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'edge-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'edge_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  edgeclaimsprodacr.azurecr.io/edge-accounting-service:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'edge_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service-prod.yaml"
                sh ('kubectl apply -f kuberneties/falcon-accounting-service-prod.yaml -n falcon')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='9b47ca1b-1814-4817-9dc9-c02f970d9553'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='edgeclaimsprodacr'
        RESOURCE_GROUP='Edge-Claims-Prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'edge-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'edge_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  edgeclaimsprodacr.azurecr.io/edge-accounting-ui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'edge_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui-prod.yaml"
                sh ('kubectl apply -f kuberneties/falcon-accounting-ui-prod.yaml -n falcon')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("client-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='9b47ca1b-1814-4817-9dc9-c02f970d9553'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='edgeclaimsprodacr'
        RESOURCE_GROUP='Edge-Claims-Prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'edge-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/client-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'edge_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  edgeclaimsprodacr.azurecr.io/cmsclient:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'edge_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-cms-ui-edge-prod.yaml"
                sh ('kubectl apply -f kuberneties/falcon-cms-ui-edge-prod.yaml -n falcon')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("cms-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='9b47ca1b-1814-4817-9dc9-c02f970d9553'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='edgeclaimsprodacr'
        RESOURCE_GROUP='Edge-Claims-Prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'edge-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'edge_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  edgeclaimsprodacr.azurecr.io/cms-services:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'edge_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-edge-cms-services-prod.yaml"
                sh ('kubectl apply -f kuberneties/falcon-edge-cms-services-prod.yaml -n falcon')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("cms-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='9b47ca1b-1814-4817-9dc9-c02f970d9553'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='edgeclaimsprodacr'
        RESOURCE_GROUP='Edge-Claims-Prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'edge-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'edge_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  edgeclaimsprodacr.azurecr.io/cmsui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'edge_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-edge-ui-prod.yaml"
                sh ('kubectl apply -f kuberneties/falcon-edge-ui-prod.yaml -n falcon')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("socket-api") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='9b47ca1b-1814-4817-9dc9-c02f970d9553'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='edgeclaimsprodacr'
        RESOURCE_GROUP='Edge-Claims-Prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'edge', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'edge_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  edgeclaimsprodacr.azurecr.io/socket-api:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'edge_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
                sh ('kubectl apply -f cicd/deployment.yaml -n falcon')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ai-backend") {
	description("AI-BACKEND DEPLOY (DEV)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'marketbasket'
    RESOURCE_GROUP        = 'marketbasket'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/AI-Backend.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hti_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/ai:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hti_dev_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' Ci/deploy.yaml"
            sh "kubectl apply -f Ci/deploy.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ai-falcon-chat-poc") {
	description("AI-FALCON-CHAT-POC DEPLOY (DEV)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'marketbasket'
    RESOURCE_GROUP        = 'marketbasket'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'dev-v1', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/falcon-chat-poc.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hti_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image marketbasket.azurecr.io/market-basket-chat-bot:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hti_dev_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' chatbot_backend/Kubernetes/deploy.yaml"
            sh "kubectl apply -f chatbot_backend/Kubernetes/deploy.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ai-frontend") {
	description("AI-FRONTEND DEPLOY (DEV)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'marketbasket'
    RESOURCE_GROUP        = 'marketbasket'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/AI-Frontend.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hti_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/ai:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hti_dev_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' Ci/deploy.yaml"
            sh "kubectl apply -f Ci/deploy.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ai-rest-api") {
	description("AI-REST-API DEPLOY (DEV)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'marketbasket'
    RESOURCE_GROUP        = 'marketbasket'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/AI-Rest-Api.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hti_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image marketbasket.azurecr.io/falcon-ai-rest-api:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hti_dev_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' deploy.yaml"
            sh "kubectl apply -f deploy.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ai-backend") {
	description("AI-BACKEND DEPLOY (PROD)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'marketbasket'
    RESOURCE_GROUP        = 'marketbasket'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/AI-Backend.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hti_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/ai:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hti_dev_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' Ci/deploy.yaml"
            sh "kubectl apply -f Ci/deploy.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ai-falcon-chat-poc") {
	description("AI-FALCON-CHAT-POC DEPLOY (PROD)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'marketbasket'
    RESOURCE_GROUP        = 'marketbasket'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'dev-v1', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/falcon-chat-poc.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hti_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image marketbasket.azurecr.io/market-basket-chat-bot:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hti_dev_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' chatbot_backend/Kubernetes/deploy.yaml"
            sh "kubectl apply -f chatbot_backend/Kubernetes/deploy.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ai-frontend") {
	description("AI-FRONTEND DEPLOY (PROD)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'marketbasket'
    RESOURCE_GROUP        = 'marketbasket'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/AI-Frontend.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hti_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/ai:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hti_dev_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' Ci/deploy.yaml"
            sh "kubectl apply -f Ci/deploy.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ai-rest-api") {
	description("AI-REST-API DEPLOY (PROD)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'marketbasket'
    RESOURCE_GROUP        = 'marketbasket'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/AI-Rest-Api.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hti_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image marketbasket.azurecr.io/falcon-ai-rest-api:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hti_dev_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' deploy.yaml"
            sh "kubectl apply -f deploy.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("monarch-service") {
	description("MONARCH-SERVICE deploy (dev)")
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconmonarch'
    RESOURCE_GROUP        = 'monarch-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'monarc-acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconmonarch.azurecr.io/dev-monarch-service:AXIOM-DEV-MONARCH-SERVICE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'monarch_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/AXIOM-DEV-MONARCH-SERVICE-NPROD-P1\$BUILD_NUMBER/g' kubernetes/axiom-service.yaml"
            sh "kubectl apply -f kubernetes/axiom-service.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("monarch-ui") {
	description("MONARCH-UI deploy (dev)")
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconmonarch'
    RESOURCE_GROUP        = 'monarch-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'monarc-acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconmonarch.azurecr.io/dev-monarch-ui:AXIOM-DEV-MONARCH-UI-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'monarch_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/AXIOM-DEV-MONARCH-UI-NPROD-P1\$BUILD_NUMBER/g' kubernetes/axiom-ui.yaml"
            sh "kubectl apply -f kubernetes/axiom-ui.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("monarch-service") {
	description("MONARCH-SERVICE deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconmonarch'
    RESOURCE_GROUP        = 'monarch-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'docker', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'monarc-acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconmonarch.azurecr.io/monarch-service:AXIOM-PROD-MONARCH-SERVICE-PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'monarc-prod-aks', serverUrl: '') {
            sh "sed -i 's/BUILD/AXIOM-PROD-MONARCH-SERVICE-PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-axiom-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-axiom-service.yaml -n monarch"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("monarch-ui") {
	description("MONARCH-UI deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconmonarch'
    RESOURCE_GROUP        = 'monarch-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'docker', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'monarc-acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconmonarch.azurecr.io/monarch-ui:AXIOM-PROD-MONARCH-UI-PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'monarc-prod-aks', serverUrl: '') {
            sh "sed -i 's/BUILD/AXIOM-PROD-MONARCH-UI-PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-axiom-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-axiom-ui.yaml -n monarch"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("monarc-service") {
	description("MONARCH-SERVICE deploy (stage)")
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconmonarch'
    RESOURCE_GROUP        = 'monarch-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'staging', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'monarc-acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconmonarch.azurecr.io/dev-monarch-service-stage:AXIOM-STAGE-MONARCH-SERVICE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'monarch_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/AXIOM-STAGE-MONARCH-SERVICE-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-axiom-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-axiom-service.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("monarc-ui") {
	description("MONARCH-UI deploy (stage)")
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconmonarch'
    RESOURCE_GROUP        = 'monarch-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'staging', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'monarc-acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconmonarch.azurecr.io/dev-monarch-ui-stage:AXIOM-STAGE-MONARCH-UI-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'monarch_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/AXIOM-STAGE-MONARCH-UI-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-axiom-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-axiom-ui.yaml -n monarch-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-service") {
	description("ACCOUNTING-SERVICE deploy (dev)")
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'edge_dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/edge-accounting-service:EDGE-ACCOUNTINGG-SERVICE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/EDGE-ACCOUNTINGG-SERVICE-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-ui") {
	description("ACCOUNTING-UI deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'edge_dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/edge-accounting-ui:EGDE-ACCOUNTING-UI-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/EGDE-ACCOUNTING-UI-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("client-ui") {
	description("CLIENT-UI deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'edge', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/client-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/cmsclient:EDGE-DEV-CLIENT-UI-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/EDGE-DEV-CLIENT-UI-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-client-ui-edge.yaml"
            sh "kubectl apply -f kuberneties/falcon-client-ui-edge.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("cms-reporting-mfe") {
	description("CMS-REPORTING-MFE deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-reporting-mfe.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/reporting-mfe:EDGE-DEV-CMS-REPORTING-MFE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/EDGE-DEV-CMS-REPORTING-MFE-NPROD-P1\$BUILD_NUMBER/g' cicd/falcon-reporting-mfe.yaml"
            sh "kubectl apply -f cicd/falcon-reporting-mfe.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("cms-service") {
	description("CMS-SERVICE deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'develop', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/cms-services:EDGE-DEV-CMS-SERVICE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD_ID/EDGE-DEV-CMS-SERVICE-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-edge-cms-services.yaml"
            sh "kubectl apply -f kuberneties/falcon-edge-cms-services.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("cms-ui") {
	description("CMS-UI deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'develop', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/cmsui:EDGE-DEV-CMS-UI-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/EDGE-DEV-CMS-UI-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-edge-cms-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-edge-cms-ui.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("communication-service") {
	description("COMMUNICATION-SERVICE deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/communication-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/communication-service-dev:EDGE-DEV-COMMUNICATION-SERVICE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/EDGE-DEV-COMMUNICATION-SERVICE-NPROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
            sh "kubectl apply -f cicd/deployment.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("edge-cms-ui-a18") {
	description("EDGE-CMS-UI-A18 deploy (dev)")
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'CMS-863', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/cmsui:NPROD-18P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-18P1\$BUILD_NUMBER/g' kuberneties/falcon-edge-ui-prod-a18.yaml"
            sh "kubectl apply -f kuberneties/falcon-edge-ui-prod-a18.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("falcon-system-ticketing-mfe") {
	description("FALCON-SYSTEM-TICKETING-MFE deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/falcon-ticketing-system-mfe.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/ticketing-mfe:EDGE-DEV-FALCON-SYS-TKT-MFE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/EDGE-DEV-FALCON-SYS-TKT-MFE-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ticketing.yaml"
            sh "kubectl apply -f kuberneties/falcon-ticketing.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("mail-mfe") {
	description("MAIL-MFE deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/mail-mfe.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/mail-mfe:EDGE-DEV-MAIL-MFE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/EDGE-DEV-MAIL-MFE-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-mail.yaml"
            sh "kubectl apply -f kuberneties/falcon-mail.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("socket-api") {
	description("SOCKET-API deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'edge-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'edge_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/socket-api:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'edge_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' cicd/edge-deployment.yaml"
            sh "kubectl apply -f cicd/edge-deployment.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ticketing-system-ui") {
	description("Ticketing System UI deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ticketing-system.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/ticketing-system:EDGE-DEV-TKT-SYT-UI-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/EDGE-DEV-TKT-SYT-UI-NPROD-P1\$BUILD_NUMBER/g' kuberneties/ticketing-system.yaml"
            sh "kubectl apply -f kuberneties/ticketing-system.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-service") {
	description("ACCOUNTING-SERVICE deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '9b47ca1b-1814-4817-9dc9-c02f970d9553'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'edgeclaimsprodacr'
    RESOURCE_GROUP        = 'Edge-Claims-Prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'edge-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'edge_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image edgeclaimsprodacr.azurecr.io/edge-accounting-service:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'edge_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service-prod.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-service-prod.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-ui") {
	description("ACCOUNTING-UI deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '9b47ca1b-1814-4817-9dc9-c02f970d9553'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'edgeclaimsprodacr'
    RESOURCE_GROUP        = 'Edge-Claims-Prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'edge-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'edge_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image edgeclaimsprodacr.azurecr.io/edge-accounting-ui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'edge_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui-prod.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-ui-prod.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("client-ui") {
	description("CLIENT-UI deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '9b47ca1b-1814-4817-9dc9-c02f970d9553'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'edgeclaimsprodacr'
    RESOURCE_GROUP        = 'Edge-Claims-Prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'edge-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/client-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'edge_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image edgeclaimsprodacr.azurecr.io/cmsclient:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'edge_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-cms-ui-edge-prod.yaml"
            sh "kubectl apply -f kuberneties/falcon-cms-ui-edge-prod.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("cms-recon-service") {
	description("CMS-RECON-SERVICE deploy (prod)")
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '9b47ca1b-1814-4817-9dc9-c02f970d9553'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'edgeclaimsprodacr'
    RESOURCE_GROUP        = 'Edge-Claims-Prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-recon-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'edge_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image edgeclaimsprodacr.azurecr.io/cms-recon-service:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'edge_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' deploy.yaml"
            sh "kubectl apply -f deploy.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("cms-report-service") {
	description("CMS-REPORT-SERVICE deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '9b47ca1b-1814-4817-9dc9-c02f970d9553'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'edgeclaimsprodacr'
    RESOURCE_GROUP        = 'Edge-Claims-Prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-report-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'edge_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image edgeclaimsprodacr.azurecr.io/cms-report-service:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'edge_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD_ID/PROD-P1\$BUILD_NUMBER/g' deploy.yaml"
            sh "kubectl apply -f deploy.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("cms-service") {
	description("CMS-SERVICE deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '9b47ca1b-1814-4817-9dc9-c02f970d9553'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'edgeclaimsprodacr'
    RESOURCE_GROUP        = 'Edge-Claims-Prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'edge-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'edge_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image edgeclaimsprodacr.azurecr.io/cms-services:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'edge_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-edge-cms-services-prod.yaml"
            sh "kubectl apply -f kuberneties/falcon-edge-cms-services-prod.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("cms-ui") {
	description("CMS-UI deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '9b47ca1b-1814-4817-9dc9-c02f970d9553'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'edgeclaimsprodacr'
    RESOURCE_GROUP        = 'Edge-Claims-Prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'edge-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'edge_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image edgeclaimsprodacr.azurecr.io/cmsui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'edge_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-edge-ui-prod.yaml"
            sh "kubectl apply -f kuberneties/falcon-edge-ui-prod.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("mail-man-service") {
	description("MAIL-MAN-SERVICE deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '9b47ca1b-1814-4817-9dc9-c02f970d9553'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'edgeclaimsprodacr'
    RESOURCE_GROUP        = 'Edge-Claims-Prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'main', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/mail-man-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'edge_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image edgeclaimsprodacr.azurecr.io/mail-man-service:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'edge_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/falcon-mail-man-service.yaml"
            sh "kubectl apply -f cicd/falcon-mail-man-service.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("socket-api") {
	description("SOCKET-API deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '9b47ca1b-1814-4817-9dc9-c02f970d9553'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'edgeclaimsprodacr'
    RESOURCE_GROUP        = 'Edge-Claims-Prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'edge', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'edge_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image edgeclaimsprodacr.azurecr.io/socket-api:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'edge_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
            sh "kubectl apply -f cicd/deployment.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-service") {
	description("ACCOUNTING-SERVICE deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'futuristic-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/accounting-service:FUTURISTIC-ACCOUNTING-SERVICE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/FUTURISTIC-ACCOUNTING-SERVICE-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-futuristic-accounting-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-futuristic-accounting-service.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-ui") {
	description("ACCOUNTING-UI deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'futuristic-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/accounting-ui:FUTURISTIC-ACCOUNTING-UI-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/FUTURISTIC-ACCOUNTING-UI-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-futuristic-accounting-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-futuristic-accounting-ui.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-service") {
	description("AMS-SERVICE deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'futuristic-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/ams-services:FUTURSTIC-AMS-SERVICE-DEV-NPROD-S1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/FUTURSTIC-AMS-SERVICE-DEV-NPROD-S1\$BUILD_NUMBER/g' kuberneties/falcon-futuristic-ams-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-futuristic-ams-service.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-ui") {
	description("AMS-UI deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'futuristic-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/amsui:FUTURISTIC-DEV-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/FUTURISTIC-DEV-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-futuristic-ams-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-futuristic-ams-ui.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-ui-upgrade") {
	description("AMS-UI deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'submission-module-action-items', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/amsui:FUTURISTIC-DEV-UPGRADE-NPROD-NP1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/FUTURISTIC-DEV-UPGRADE-NPROD-NP1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-ui.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("socket-api") {
	description("SOCKET-API deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/amsui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
            sh "kubectl apply -f cicd/deployment.yaml -n monarch"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-service") {
	description("ACCOUNTING-SERVICE deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'futuristic', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/accounting-service:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'futuristic_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-ui") {
	description("ACCOUNTING-UI deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'futuristic', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/accounting-ui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'futuristic_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-service") {
	description("AMS-SERVICE deploy (prod)")
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'futuristic', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/ams-services:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'futuristic_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-service.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-ui") {
	description("AMS-UI deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'futuristic', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/amsui:FUTURISTIC-PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'futuristic_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/FUTURISTIC-PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-ui.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("socket-api") {
	description("SOCKET-API deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'falcon-futuristic-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/socket-api:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'futuristic_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
            sh "kubectl apply -f cicd/deployment.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-service") {
	description("AMS-SERVICE deploy (staging)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'futuristic-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/ams-services:FUTURISTIC-AMS-SERVICE-STAGE-NPROD-S1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/FUTURISTIC-AMS-SERVICE-STAGE-NPROD-S1\$BUILD_NUMBER/g' kuberneties/falcon-futuristic-ams-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-futuristic-ams-service.yaml -n falcon-stage"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-ui") {
	description("AMS-UI deploy (staging)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'futuristic-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/amsui:FUTURISTIC-STAGE-NPROD-S1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/FUTURISTIC-STAGE-NPROD-S1\$BUILD_NUMBER/g' kuberneties/falcon-futuristic-ams-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-futuristic-ams-ui.yaml -n falcon-stage"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("hightech-backend") {
	description("HIGH-TECH BACKEND deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'htifrontend'
    RESOURCE_GROUP        = 'hightech-frontend-dev'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'development', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/hightech-backend.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hightech_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image htifrontend.azurecr.io/hightech-backend:NPROD-D1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hightech_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-D1\$BUILD_NUMBER/g' Kubernetes/hightech-insurance-backend.yaml"
            sh "kubectl apply -f Kubernetes/hightech-insurance-backend.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("hightech-frontend") {
	description("HIGH-TECH FRONTEND deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'htifrontend'
    RESOURCE_GROUP        = 'hightech-frontend-dev'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'development', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/hightech-frontend.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hightech_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image htifrontend.azurecr.io/hightech-insurance-frontend:NPROD-D1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hightech_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-D1\$BUILD_NUMBER/g' kubernetes/hightech-insurance-frontend.yaml"
            sh "kubectl apply -f kubernetes/hightech-insurance-frontend.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("hightech-backend") {
	description("HIGH-TECH BACKEND deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'htifrontend'
    RESOURCE_GROUP        = 'hightech-frontend-dev'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'release', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/hightech-backend.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hightech_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image htifrontend.azurecr.io/hightech-backend:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile.prod .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hightech-latest-frontend-prod', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' Kubernetes/hightech-insurance-backend.yaml"
            sh "kubectl apply -f Kubernetes/hightech-insurance-backend.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("hightech-frontend") {
	description("HIGH-TECH FRONTEND deploy (prod)")
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'htifrontend'
    RESOURCE_GROUP        = 'hightech-frontend-dev'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'release', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/hightech-frontend.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hightech_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image htifrontend.azurecr.io/hightech-frontend:PROD-PF1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hightech-latest-frontend-prod', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-PF1\$BUILD_NUMBER/g' kubernetes/hightech-insurance-frontend.yaml"
            sh "kubectl apply -f kubernetes/hightech-insurance-frontend.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("hightech-backend") {
	description("HIGH-TECH BACKEND deploy (staging)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'htifrontend'
    RESOURCE_GROUP        = 'hightech-frontend-dev'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'staging', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/hightech-backend.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hightech_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image htifrontend.azurecr.io/hightech-backend:NPROD-S1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hightech_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-S1\$BUILD_NUMBER/g' Kubernetes/hightech-insurance-backend.yaml"
            sh "kubectl apply -f Kubernetes/hightech-insurance-backend.yaml -n falcon-stage"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("hightech-frontend") {
	description("HIGH-TECH FRONTEND deploy (staging)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '5a915dcf-4601-4479-a20d-2ce32f81208c'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'htifrontend'
    RESOURCE_GROUP        = 'hightech-frontend-dev'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'staging', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/hightech-frontend.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'hightech_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image htifrontend.azurecr.io/hightech-insurance-frontend:NPROD-S1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'hightech_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-S1\$BUILD_NUMBER/g' kubernetes/hightech-insurance-frontend.yaml"
            sh "kubectl apply -f kubernetes/hightech-insurance-frontend.yaml -n falcon-stage"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-service") {
	description("ACCOUNTING-SERVICE deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/accounting-service-dev:LINKS-ACCOUNTING-SERVICE-DEV-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/LINKS-ACCOUNTING-SERVICE-DEV-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service-dev.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-service-dev.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-ui") {
	description("ACCOUNTING-UI deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/accounting-ui-dev:LINKS-ACCOUNTING-UI-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/LINKS-ACCOUNTING-UI-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui-dev.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-ui-dev.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-service") {
	description("AMS-SERVICE deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/ams-services:LINKS-AMS-SERVICE-DEV-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/LINKS-AMS-SERVICE-DEV-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service-dev.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-service-dev.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-ui") {
	description("AMS-UI deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/amsui-dev:LINKS-DEV-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/LINKS-DEV-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui-dev.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-ui-dev.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("socket-api") {
	description("SOCKET-API deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/socket-api:LINKS-DEV-SOCKET-API-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/LINKS-DEV-SOCKET-API-NPROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
            sh "kubectl apply -f cicd/deployment.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-service") {
	description("ACCOUNTING-SERVICE deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/accounting-service:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon-prod"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-ui") {
	description("ACCOUNTING-UI deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/accounting-ui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon-prod"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-service") {
	description("AMS-SERVICE deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/ams-services:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-service.yaml -n falcon-prod"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-ui") {
	description("AMS-UI deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/amsui:LINKS-PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/LINKS-PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-ui.yaml -n falcon-prod"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("socket-api") {
	description("SOCKET-API deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'falcon-futuristic-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'falconlinks',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/socket-api:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'falcon-links-prod', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
            sh "kubectl apply -f cicd/deployment.yaml -n falcon-prod"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-service") {
	description("ACCOUNTING-SERVICE deploy (staging)")
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/accounting-service:LINKS-ACCOUNTING-SERVICE-STAGE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/LINKS-ACCOUNTING-SERVICE-STAGE-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-ui") {
	description("ACCOUNTING-UI deploy (staging)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/accounting-ui-stage:LINKS-ACCOUNTING-UI-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/LINKS-ACCOUNTING-UI-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-service") {
	description("AMS-SERVICE deploy (staging)")
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/ams-services-stage:LINKS-AMS-SERVICE-STAGE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/LINKS-AMS-SERVICE-STAGE-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-service.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-ui") {
	description("AMS-UI deploy (staging)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = 'bd1f4446-a049-4667-ab81-1a0c8e690da4'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconlinks'
    RESOURCE_GROUP        = 'falcon-links-prod'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'links_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconlinks.azurecr.io/amsui-stage:LINKS-STAGING-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'links_nprod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/LINKS-STAGING-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-ui.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("socket-api") {
	description("SOCKET-API deploy (staging)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'links-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/socket-api:LINKS-STAGE-SOCKET-API-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'nta_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/LINKS-STAGE-SOCKET-API-NPROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
            sh "kubectl apply -f cicd/deployment.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-service") {
	description("ACCOUNTING-SERVICE deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/accounting-service:NTA-ACCOUNTING-SERVICE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NTA-ACCOUNTING-SERVICE-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-ui") {
	description("ACCOUNTING-UI deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/accounting-ui:NTA-ACCOUNTING-UI-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NTA-ACCOUNTING-UI-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-service") {
	description("AMS-SERVICE deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/ams-services:NTA-AMS-SERVICE-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NTA-AMS-SERVICE-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-service.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-ui") {
	description("AMS-UI deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/amsui:NTA-DEV-NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NTA-DEV-NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-ui.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("socket-api") {
	description("SOCKET-API deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/socket-api:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'nta_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
            sh "kubectl apply -f cicd/deployment.yaml -n monarch"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-service") {
	description("ACCOUNTING-SERVICE deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'nta', credentialsId: 'git-clone', url: ''https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/accounting-service:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'nta_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-ui") {
	description("ACCOUNTING-UI deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/accounting-ui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'nta_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-service") {
	description("AMS-SERVICE deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/ams-services:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'nta_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-service.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("ams-ui") {
	description("AMS-UI deploy (prod)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/amsui:NTA-PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'nta_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NTA-PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui.yaml"
            sh "kubectl apply -f kuberneties/falcon-ams-ui.yaml -n falcon"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("socket-api") {
	description("SOCKET-API deploy (dev)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/socket-api:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'nta_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
            sh "kubectl apply -f cicd/deployment.yaml -n monarch"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
    }
}"""		}
	}
	disabled(false)
}

pipelineJob("work-365-service") {
	description("work-365-SERVICE DEPLOY (DEV)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'release', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/work-365-service.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/work-365-service:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' Kubernetes/work-365-service.yaml"
            sh "kubectl apply -f Kubernetes/work-365-service.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("work-365-ui") {
	description("WORK-365-UI DEPLOY (DEV)")
	logRotator(5)
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
  agent any
  options {
    disableConcurrentBuilds(abortPrevious: true)
  }
  environment {
    AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
    AZURE_TENANT_ID       = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
    CONTAINER_REGISTRY    = 'falconsystem'
    RESOURCE_GROUP        = 'cloudapps'
  }
  stages {
    stage('Clone') {
      steps {
        git branch: 'release', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/work-365-ui.git'
      }
    }
    stage('Build') {
      steps {
        withCredentials([usernamePassword(
          credentialsId: 'nta_prod_acr',
          usernameVariable: 'AZURE_CLIENT_ID',
          passwordVariable: 'AZURE_CLIENT_SECRET'
        )]) {
          sh "az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID"
          sh "az account set -s \$AZURE_SUBSCRIPTION_ID"
          sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
          sh 'az acr build --image falconsystem.azurecr.io/work-365-ui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
        }
      }
    }
    stage('K8S Deploy') {
      steps {
        script {
          withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
            sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kubernetes/work-365-ui.yaml"
            sh "kubectl apply -f kubernetes/work-365-ui.yaml -n falcon-dev"
          }
        }
      }
    }
  }
   post {
      always {
        cleanWs()
      }
   }
}"""		}
	}
	disabled(false)
}

pipelineJob("accounting-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'futuristic', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/accounting-service:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'futuristic_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
                sh ('kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon')
             }
           }
         }
       }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'futuristic', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/accounting-ui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
       stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'futuristic_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
                sh ('kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'futuristic', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                    sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                    sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                    sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                    sh 'az acr build --image falconsystem.azurecr.io/ams-services:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'futuristic_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service.yaml"
             sh ('kubectl apply -f kuberneties/falcon-ams-service.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'futuristic', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/amsui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'futuristic_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui.yaml"
             sh ('kubectl apply -f kuberneties/falcon-ams-ui.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("socket-api") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/socket-api:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
       /* stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'nta_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
             sh ('kubectl apply -f cicd/deployment.yaml -n monarch')
             }
             }
         }
         }*/
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/accounting-service:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
                sh ('kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon-prod')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/accounting-ui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
      stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
             sh ('kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon-prod')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/ams-services:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
      stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service.yaml"
             sh ('kubectl apply -f kuberneties/falcon-ams-service.yaml -n falcon-prod')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/amsui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
      stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui.yaml"
             sh ('kubectl apply -f kuberneties/falcon-ams-ui.yaml -n falcon-prod')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("socket-api") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-prod', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/socket-api:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
       stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
             sh ('kubectl apply -f cicd/deployment.yaml -n falcon-prod')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("Liquibase Test") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""    pipeline {
        agent any // Or agent { docker { image 'liquibase/liquibase' } }
        stages {
            stage('Liquibase Update') {
                steps {
                    sh 'liquibase --version'
                }
            }
        }
    }"""		}
	}
	disabled(false)
}

pipelineJob("accounting-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                    sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                    sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                    sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                    sh 'az acr build --image falconsystem.azurecr.io/accounting-service:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                }
            }
        }
       stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'nta_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
             sh ('kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon')
             }
        }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/accounting-ui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'nta_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
             sh ('kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                    sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                    sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                    sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                    sh 'az acr build --image falconsystem.azurecr.io/ams-services:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'nta_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service.yaml"
             sh ('kubectl apply -f kuberneties/falcon-ams-service.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/amsui:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'nta_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui.yaml"
                sh ('kubectl apply -f kuberneties/falcon-ams-ui.yaml -n falcon')
             }
            }
         }
        }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("socket-api") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/socket-api:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
       /* stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'nta_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
             sh ('kubectl apply -f cicd/deployment.yaml -n monarch')
             }
             }
         }
         }*/
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("monarc-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconmonarch'
        RESOURCE_GROUP='monarch-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'monarc-acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconmonarch.azurecr.io/dev-monarch-service:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'monarch_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kubernetes/axiom-service.yaml"
             sh ('kubectl apply -f kubernetes/axiom-service.yaml -n monarch-dev')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("monarc-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconmonarch'
        RESOURCE_GROUP='monarch-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'monarc-acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  falconmonarch.azurecr.io/dev-monarch-ui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'monarch_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kubernetes/axiom-ui.yaml"
             sh ('kubectl apply -f kubernetes/axiom-ui.yaml -n monarch-dev')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("monarc-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconmonarch'
        RESOURCE_GROUP='monarch-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'staging', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'monarc-acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconmonarch.azurecr.io/dev-monarch-service-stage:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'monarch_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-axiom-service.yaml"
             sh ('kubectl apply -f kuberneties/falcon-axiom-service.yaml -n monarch-dev')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("monarc-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='30709783-d4a9-43d9-bfbc-8f3f7fad5e9a'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconmonarch'
        RESOURCE_GROUP='monarch-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'staging', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/monarch-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'monarc-acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  falconmonarch.azurecr.io/dev-monarch-ui-stage:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'monarch_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-axiom-ui.yaml"
             sh ('kubectl apply -f kuberneties/falcon-axiom-ui.yaml -n monarch-dev')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'edge_dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  falconsystem.azurecr.io/edge-accounting-service:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
                sh ('kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon-dev')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'edge_dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  falconsystem.azurecr.io/edge-accounting-ui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
                sh ('kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon-dev')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("client-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'edge', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/client-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  falconsystem.azurecr.io/cmsclient:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-client-ui-edge.yaml"
                sh ('kubectl apply -f kuberneties/falcon-client-ui-edge.yaml -n falcon-dev')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("cms-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'develop', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  falconsystem.azurecr.io/cms-services:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD_ID/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-edge-cms-services.yaml"
                sh ('kubectl apply -f kuberneties/falcon-edge-cms-services.yaml -n falcon-dev')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("cms-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'develop', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  falconsystem.azurecr.io/cmsui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-edge-cms-ui.yaml"
                sh ('kubectl apply -f kuberneties/falcon-edge-cms-ui.yaml -n falcon-dev')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("edge-cms-ui-a18") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'CMS-863', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/cms-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  falconsystem.azurecr.io/cmsui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-edge-ui-prod-a18.yaml"
                sh ('kubectl apply -f kuberneties/falcon-edge-ui-prod-a18.yaml -n falcon-dev')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("socket-api") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID='9b47ca1b-1814-4817-9dc9-c02f970d9553'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='edgeclaimsprodacr'
        RESOURCE_GROUP='Edge-Claims-Prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'edge', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'edge_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image  edgeclaimsprodacr.azurecr.io/socket-api:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'edge_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
                sh ('kubectl apply -f cicd/deployment.yaml -n falcon')
             }
             }
         }
         }
    }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'futuristic-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/accounting-service:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-futuristic-accounting-service.yaml"
             sh ('kubectl apply -f kuberneties/falcon-futuristic-accounting-service.yaml -n falcon-dev')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'futuristic-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/accounting-ui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-futuristic-accounting-ui.yaml"
             sh ('kubectl apply -f kuberneties/falcon-futuristic-accounting-ui.yaml -n falcon-dev')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'futuristic-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/ams-services:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-futuristic-ams-service.yaml"
             sh ('kubectl apply -f kuberneties/falcon-futuristic-ams-service.yaml -n falcon-dev')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'futuristic-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/amsui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-futuristic-ams-ui.yaml"
             sh ('kubectl apply -f kuberneties/falcon-futuristic-ams-ui.yaml -n falcon-dev')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("socket-api") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/socket-api:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
       /* stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'nta_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
             sh ('kubectl apply -f cicd/deployment.yaml -n monarch')
             }
             }
         }
         }*/
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/accounting-service-dev:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service-dev.yaml"
                sh ('kubectl apply -f kuberneties/falcon-accounting-service-dev.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/accounting-ui-dev:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
      stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui-dev.yaml"
             sh ('kubectl apply -f kuberneties/falcon-accounting-ui-dev.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/ams-services:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
      stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service-dev.yaml"
             sh ('kubectl apply -f kuberneties/falcon-ams-service-dev.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/amsui-dev:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
      stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui-dev.yaml"
                sh ('kubectl apply -f kuberneties/falcon-ams-ui-dev.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("socket-api") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/socket-api:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
       stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
             sh ('kubectl apply -f cicd/deployment.yaml -n falcon-prod')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/accounting-service:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
                sh ('kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/accounting-ui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
      stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
             sh ('kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/ams-services:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
      stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service.yaml"
             sh ('kubectl apply -f kuberneties/falcon-ams-service.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='bd1f4446-a049-4667-ab81-1a0c8e690da4'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconlinks'
        RESOURCE_GROUP='falcon-links-prod'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'links-stage', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'links_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconlinks.azurecr.io/amsui-stage:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
      stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'links_nprod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui.yaml"
                sh ('kubectl apply -f kuberneties/falcon-ams-ui.yaml -n falcon')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("socket-api") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/socket-api:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
       /* stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'nta_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
             sh ('kubectl apply -f cicd/deployment.yaml -n monarch')
             }
             }
         }
         }*/
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/accounting-service:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
       stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-service.yaml"
             sh ('kubectl apply -f kuberneties/falcon-accounting-service.yaml -n falcon-dev')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("accounting-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/accounting-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/accounting-ui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-accounting-ui.yaml"
             sh ('kubectl apply -f kuberneties/falcon-accounting-ui.yaml -n falcon-dev')
             }
             }
         }
    }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-service.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/ams-services:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
        stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-service.yaml"
             sh ('kubectl apply -f kuberneties/falcon-ams-service.yaml -n falcon-dev')
             }
             }
         }
         }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("ams-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/ams-ui.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/amsui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
       stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'non_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kuberneties/falcon-ams-ui.yaml"
             sh ('kubectl apply -f kuberneties/falcon-ams-ui.yaml -n falcon-dev')
             }
           }
         }
       }
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("socket-api") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""
pipeline {
    agent any
    environment {
        AZURE_SUBSCRIPTION_ID='2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID='841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY='falconsystem'
        RESOURCE_GROUP='cloudapps'
    }

    stages {
        stage('Clone') {
           
            steps {
                git branch: 'nta', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/socket-api.git'
            }
        }
        stage('Build') {
         
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                            sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                            sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                            sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP  --expose-token'
                            sh 'az acr build --image falconsystem.azurecr.io/socket-api:PROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile . '
                        }
            }
        }
       /* stage ('K8S Deploy') {
         steps {
             script {
             withKubeConfig( credentialsId: 'nta_prod_aks',serverUrl: '') {
                sh "sed -i 's/BUILD/PROD-P1\$BUILD_NUMBER/g' cicd/deployment.yaml"
             sh ('kubectl apply -f cicd/deployment.yaml -n monarch')
             }
             }
         }
         }*/
    }
     post {
    always {
       cleanWs()
    }
  }
}"""		}
	}
	disabled(false)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("office_360-ui") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY = 'falconsystem'
        RESOURCE_GROUP = 'cloudapps'
    }

    stages {
        stage('Clone') {
            steps {
                git branch: 'development', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/work-365-ui.git'
            }
        }

        stage('Build') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                    sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                    sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                    sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
                    sh 'az acr build --image falconsystem.azurecr.io/work-365-ui:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
                }
            }
        }

        stage('K8S Deploy') {
            steps {
                script {
                    withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
                        sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' kubernetes/work-365-ui.yaml"
                        sh 'kubectl apply -f kubernetes/work-365-ui.yaml -n falcon-dev'
                    }
                }
            }
        }
    }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

pipelineJob("work-365-service") {
	description()
	keepDependencies(false)
	definition {
		cpsScm {
"""pipeline {
    agent any

    environment {
        AZURE_SUBSCRIPTION_ID = '2b623cec-1a6a-42d6-b50b-a7e66ec4c575'
        AZURE_TENANT_ID = '841439a4-95bf-4cc0-ae27-ecaf9ce8408f'
        CONTAINER_REGISTRY = 'falconsystem'
        RESOURCE_GROUP = 'cloudapps'
    }

    stages {
        stage('Clone') {
            steps {
                git branch: 'dev', credentialsId: 'git-clone', url: 'https://github.com/FALCONSYSTEMGROUP/work-365-service.git'
            }
        }

        stage('Build') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'nta_prod_acr', passwordVariable: 'AZURE_CLIENT_SECRET', usernameVariable: 'AZURE_CLIENT_ID')]) {
                    sh 'az login --service-principal -u \$AZURE_CLIENT_ID -p \$AZURE_CLIENT_SECRET -t \$AZURE_TENANT_ID' 
                    sh 'az account set -s \$AZURE_SUBSCRIPTION_ID'
                    sh 'az acr login --name \$CONTAINER_REGISTRY --resource-group \$RESOURCE_GROUP --expose-token'
                    sh 'az acr build --image falconsystem.azurecr.io/work-365-service:NPROD-P1\$BUILD_NUMBER --registry \$CONTAINER_REGISTRY --file Dockerfile .'
                }
            }
        }

        stage('K8S Deploy') {
            steps {
                script {
                    withKubeConfig(credentialsId: 'non_prod_aks', serverUrl: '') {
                        sh "sed -i 's/BUILD/NPROD-P1\$BUILD_NUMBER/g' Kubernetes/work-365-service.yaml"
                        sh 'kubectl apply -f Kubernetes/work-365-service.yaml -n falcon-dev'
                    }
                }
            }
        }
    }
}"""		}
	}
	disabled(true)
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

job("SEED") {
	description()
	keepDependencies(false)
	scm {
		git {
			remote {
				github("FALCONSYSTEMGROUP/seed-job", "https")
				credentials("git-clone")
			}
			branch("*/main")
		}
	}
	disabled(false)
	triggers {
		githubPush()
	}
	concurrentBuild(false)
	steps {
		dsl {
			ignoreExisting(true)
			removeAction("IGNORE")
			removeViewAction("IGNORE")
			lookupStrategy("JENKINS_ROOT")
		}
	}
	wrappers {
		preBuildCleanup {
			deleteDirectories(false)
			cleanupParameter()
		}
	}
	configure {
		it / 'properties' / 'jenkins.model.BuildDiscarderProperty' {
			strategy {
				'daysToKeep'('5')
				'numToKeep'('5')
				'artifactDaysToKeep'('-1')
				'artifactNumToKeep'('-1')
			}
		}
	}
}

listView("Jenkins Falcon") {
	jobs {
		name("Ai-Rest-Api")
		name("chatboat")
		name("AI-Rest-API")
		name("Data-Extract-App")
		name("monarc-service")
		name("monarc-ui")
		name("accounting-service")
		name("accounting-ui")
		name("client-ui")
		name("cms-service")
		name("cms-ui")
		name("socket-api")
		name("ai-backend")
		name("ai-falcon-chat-poc")
		name("ai-frontend")
		name("ai-rest-api")
		name("ai-backend")
		name("ai-falcon-chat-poc")
		name("ai-frontend")
		name("ai-rest-api")
		name("monarch-service")
		name("monarch-ui")
		name("monarch-service")
		name("monarch-ui")
		name("monarc-service")
		name("monarc-ui")
		name("accounting-service")
		name("accounting-ui")
		name("client-ui")
		name("cms-reporting-mfe")
		name("cms-service")
		name("cms-ui")
		name("communication-service")
		name("edge-cms-ui-a18")
		name("falcon-system-ticketing-mfe")
		name("mail-mfe")
		name("socket-api")
		name("ticketing-system-ui")
		name("accounting-service")
		name("accounting-ui")
		name("client-ui")
		name("cms-recon-service")
		name("cms-report-service")
		name("cms-service")
		name("cms-ui")
		name("mail-man-service")
		name("socket-api")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("ams-ui-upgrade")
		name("socket-api")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("ams-service")
		name("ams-ui")
		name("hightech-backend")
		name("hightech-frontend")
		name("hightech-backend")
		name("hightech-frontend")
		name("hightech-backend")
		name("hightech-frontend")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("work-365-service")
		name("work-365-ui")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("Liquibase Test")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("monarc-service")
		name("monarc-ui")
		name("monarc-service")
		name("monarc-ui")
		name("accounting-service")
		name("accounting-ui")
		name("client-ui")
		name("cms-service")
		name("cms-ui")
		name("edge-cms-ui-a18")
		name("socket-api")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("accounting-service")
		name("accounting-ui")
		name("ams-service")
		name("ams-ui")
		name("socket-api")
		name("office_360-ui")
		name("work-365-service")
		name("SEED")
	}
	columns {
		status()
		weather()
		name()
		lastSuccess()
		lastFailure()
		lastDuration()
		buildButton()
	}
}
