#!/usr/bin/env bash
set -euo pipefail

version=${AURORA_SJS_VERSION:?Set the published Aurora SJS version}
if [[ ! "$version" =~ ^0\.1\.0-dev\.[0-9a-f]{40}$ ]]; then
  printf 'Expected an immutable Aurora SJS development version.\n' >&2
  exit 1
fi

registry=https://maven.pkg.github.com/aurora-constellations/dataimportcsv3s
public_maven=https://raw.githubusercontent.com/Aurora-Constellations/dataimportcsv3s/aurora-sjs-maven
maven_path=com/aurora/sjs
artifacts=(dataimportcsv3s_3 dataimportcsv3s_sjs1_3)
suffixes=(.pom .jar -sources.jar -javadoc.jar)

umask 077
temp_dir=$(mktemp -d "${RUNNER_TEMP:?}/aurora-sjs-registry.XXXXXX")
trap 'rm -r -- "$temp_dir"' EXIT
netrc="$temp_dir/github.netrc"
printf 'machine maven.pkg.github.com login %s password %s\n' "$GITHUB_ACTOR" "$GITHUB_TOKEN" > "$netrc"
settings="$temp_dir/settings.xml"
cat > "$settings" <<'XML'
<settings>
  <servers>
    <server>
      <id>aurora-sjs-github</id>
      <username>${env.GITHUB_ACTOR}</username>
      <password>${env.GITHUB_TOKEN}</password>
    </server>
  </servers>
</settings>
XML

# Return 0 for a byte-identical publication, 1 for an absent version, 2 for a
# partial upload, and 3 for an access error or an immutable artifact conflict.
registry_status() {
  local artifact=$1 source=$2 suffix code filename matches=0
  for suffix in "${suffixes[@]}"; do
    filename="$artifact-$version$suffix"
    code=$(curl --silent --show-error --location --proto '=https' --proto-redir '=https' \
      --retry 2 --max-time 90 --netrc-file "$netrc" --write-out '%{http_code}' \
      --output "$temp_dir/registry-file" "$registry/$maven_path/$artifact/$version/$filename") || return 3
    case "$code" in
      200)
        if ! cmp -s "$source$suffix" "$temp_dir/registry-file"; then
          printf 'Existing GitHub Packages artifact differs: %s\n' "$filename" >&2
          return 3
        fi
        ((matches += 1))
        ;;
      404) ;;
      *)
        printf 'GitHub Packages returned HTTP %s for %s.\n' "$code" "$filename" >&2
        return 3
        ;;
    esac
  done
  if (( matches == ${#suffixes[@]} )); then return 0; fi
  if (( matches == 0 )); then return 1; fi
  return 2
}

for artifact in "${artifacts[@]}"; do
  source="$temp_dir/$artifact-$version"
  for suffix in "${suffixes[@]}"; do
    curl --fail --silent --show-error --location --proto '=https' --proto-redir '=https' \
      --retry 5 --retry-all-errors --max-time 90 --output "$source$suffix" \
      "$public_maven/$maven_path/$artifact/$version/$artifact-$version$suffix"
    test -s "$source$suffix"
  done

  if registry_status "$artifact" "$source"; then
    printf '%s %s is already published and matches the public Maven files.\n' "$artifact" "$version"
    continue
  else
    status=$?
    if [[ "$status" -ne 1 ]]; then
      printf 'Refusing to replace existing files for %s %s or publish without verified read access.\n' "$artifact" "$version" >&2
      exit 1
    fi
  fi

  mvn --batch-mode --no-transfer-progress --settings "$settings" \
    org.apache.maven.plugins:maven-deploy-plugin:3.1.4:deploy-file \
    -DrepositoryId=aurora-sjs-github -Durl="$registry" -DgeneratePom=false \
    -Dfile="$source.jar" -DpomFile="$source.pom" \
    -Dsources="$source-sources.jar" -Djavadoc="$source-javadoc.jar"

  verified=false
  for delay in 0 2 4 8 16; do
    sleep "$delay"
    if registry_status "$artifact" "$source"; then
      verified=true
      break
    else
      status=$?
      if [[ "$status" -eq 3 ]]; then exit 1; fi
    fi
  done
  if [[ "$verified" != true ]]; then
    printf 'GitHub Packages publication could not be verified for %s %s.\n' "$artifact" "$version" >&2
    exit 1
  fi
  printf 'Published and verified %s %s in GitHub Packages.\n' "$artifact" "$version"
done
